# salesforce-app
# Salesforce Integration with Spring Boot

## Overview

This project demonstrates integration between a Spring Boot application and Salesforce using OAuth 2.0 (PKCE). It provides REST APIs to authenticate with Salesforce and interact with Validation Rules via the Tooling API.

## Features

* OAuth 2.0 authentication with Salesforce (PKCE flow)
* Secure handling of client credentials (externalized configuration)
* Retrieve Salesforce Validation Rules
* Enable or disable Validation Rules via API

## Tech Stack

* Java
* Spring Boot
* REST APIs
* Salesforce OAuth 2.0
* Maven

## Configuration

Create an `application.properties` file in:

```
src/main/resources/
```

Add the following:

```
salesforce.client.id=YOUR_CLIENT_ID
salesforce.client.secret=YOUR_CLIENT_SECRET
salesforce.redirect.uri=http://localhost:8080/salesforce/callback
salesforce.token.url=https://login.salesforce.com/services/oauth2/token
```

> Note: Do not commit this file. Use `.gitignore` to exclude it.

## Running the Application

1. Clone the repository
2. Add your Salesforce credentials in `application.properties`
3. Run the application:

```
mvn spring-boot:run
```

4. Open in browser:

```
http://localhost:8080/salesforce/login
```

## API Endpoints

* `GET /salesforce/login`
  Initiates OAuth flow

* `GET /salesforce/callback`
  Handles authorization code and retrieves access token

* `GET /salesforce/rules`
  Fetches validation rules from Salesforce

* `GET /salesforce/toggle/{id}/{status}`
  Updates validation rule status (true/false)

## Notes

* Uses Salesforce Tooling API (v59.0)
* Requires a configured Salesforce Connected App
* PKCE is used for enhanced security during OAuth flow

## Author

Nagaraju
