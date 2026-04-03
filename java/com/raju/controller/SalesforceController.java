package com.raju.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.security.MessageDigest;
import java.util.Base64;

@RestController
@RequestMapping("/salesforce")
public class SalesforceController {

    // ✅ SECURE CONFIG (NO HARDCODE)
    @Value("${salesforce.client.id}")
    private String clientId;

    @Value("${salesforce.client.secret}")
    private String clientSecret;

    @Value("${salesforce.redirect.uri}")
    private String redirectUri;

    @Value("${salesforce.token.url}")
    private String tokenUrl;

    // PKCE verifier (can keep static or move to config)
    private static final String CODE_VERIFIER = "raju123456";

    private String accessToken = "";
    private String instanceUrl = "";

    private final RestTemplate restTemplate = new RestTemplate();

    // ✅ HOME
    @GetMapping("/")
    public String home() {
        return "Salesforce Integration Running 🚀";
    }

    // ✅ Generate Code Challenge
    private String generateCodeChallenge(String verifier) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(verifier.getBytes("UTF-8"));
        return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
    }

    // ✅ LOGIN
    @GetMapping("/login")
    public String login() {
        try {
            String challenge = generateCodeChallenge(CODE_VERIFIER);

            return "👉 Open this URL:\n\n" +
                    "https://login.salesforce.com/services/oauth2/authorize" +
                    "?response_type=code" +
                    "&client_id=" + clientId +
                    "&redirect_uri=" + redirectUri +
                    "&code_challenge=" + challenge +
                    "&code_challenge_method=S256";

        } catch (Exception e) {
            return "❌ ERROR: " + e.getMessage();
        }
    }

    // ✅ CALLBACK → TOKEN
    @GetMapping("/callback")
    public String getToken(@RequestParam("code") String code) {

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
            params.add("grant_type", "authorization_code");
            params.add("code", code);
            params.add("client_id", clientId);
            params.add("client_secret", clientSecret);
            params.add("redirect_uri", redirectUri);
            params.add("code_verifier", CODE_VERIFIER);

            HttpEntity<MultiValueMap<String, String>> request =
                    new HttpEntity<>(params, headers);

            ResponseEntity<String> response =
                    restTemplate.postForEntity(tokenUrl, request, String.class);

            String body = response.getBody();

            accessToken = extract(body, "access_token");
            instanceUrl = extract(body, "instance_url");

            return "✅ Login Success\n\n" + body;

        } catch (Exception e) {
            return "❌ ERROR: " + e.getMessage();
        }
    }

    // ✅ GET VALIDATION RULES
    @GetMapping("/rules")
    public String getRules() {

        if (accessToken.isEmpty()) {
            return "❌ Please login first (/salesforce/login)";
        }

        try {
            String url = instanceUrl +
                    "/services/data/v59.0/tooling/query/?q=SELECT+Id,ValidationName,Active+FROM+ValidationRule";

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);

            HttpEntity<String> request = new HttpEntity<>(headers);

            ResponseEntity<String> response =
                    restTemplate.exchange(url, HttpMethod.GET, request, String.class);

            return response.getBody();

        } catch (Exception e) {
            return "❌ ERROR: " + e.getMessage();
        }
    }

    // ✅ TOGGLE RULE
    @GetMapping("/toggle/{id}/{status}")
    public String toggleRule(@PathVariable String id, @PathVariable boolean status) {

        if (accessToken.isEmpty()) {
            return "❌ Please login first";
        }

        try {
            String url = instanceUrl +
                    "/services/data/v59.0/tooling/sobjects/ValidationRule/" + id;

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);
            headers.setContentType(MediaType.APPLICATION_JSON);

            headers.add("X-HTTP-Method-Override", "PATCH");

            String body = "{ \"Active\": " + status + " }";

            HttpEntity<String> request = new HttpEntity<>(body, headers);

            restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    String.class
            );

            return "✅ Rule Updated Successfully";

        } catch (Exception e) {
            return "❌ ERROR: " + e.getMessage();
        }
    }

    // ✅ HELPER
    private String extract(String json, String key) {
        String pattern = "\"" + key + "\":\"";
        int start = json.indexOf(pattern) + pattern.length();
        int end = json.indexOf("\"", start);
        return json.substring(start, end);
    }
}