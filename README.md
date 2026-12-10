


# Open Education API Implementation Quickstart 
# Notice: Draft/Preliminary v6 Implementation

## Getting started

This project provides the OEAPI/OOAPI infrastructure (the Endpoint itself) and guides you on how to load your own data. 
The Open Education API is known in Dutch as the “Open Onderwijs API” (OOAPI), which is why the term “OOAPI” is sometimes also used throughout this implementation.

We recommend that you take at least a quick look at the [Open Education API](https://openonderwijsapi.nl/#/) specification to familiarize yourself with the basic concepts of OEAPI/OOAPI and its purpose. 
This implementation is based on version 6 of the Open Education API specification (https://oeapi.eu/v6.0/, OpenAPI document: https://oeapi.eu/specification/v6.0/oeapi-6.0-rc.3.json).

Requests may ask for the version explicitly with `Accept: application/vnd.oeapi+json;version=6.0`; responses are served as `application/vnd.oeapi+json;version=6.0` and errors as `application/problem+json`. A request for another major version is answered with `406 Not Acceptable`.

Upgrading an existing installation built on OEAPI v5? Read [docs/migration-v5-to-v6.md](./docs/migration-v5-to-v6.md) and run [docs/sql/v5-to-v6-migration.sql](./docs/sql/v5-to-v6-migration.sql) on your database before starting the new version.


## Installing the OEAPI EndPoint

Installing the EndPoint could be done in two ways; as a docker component or compiling sources and running it as a jar.

### The easy way with Docker

The easiest way to install it is deploying it in docker container.

It is as simple as this:

```bash

# git clone git@github.com/open-education-api/oeapi-endpoint-quickstart.git

git clone https://github.com/open-education-api/oeapi-endpoint-quickstart.git

cd oeapi-endpoint-quickstart 

./start_oeapi.sh   # And select your option; try and test, devel, prod..) 


```
(The application might restart several times at startup waiting to MySQL to be up)

At installation, start it with `./start_oeapi.sh`, not with `docker compose up` 
directly. 

A freshly cloned checkout has no `.env` and no `config/` directory: the script 
creates both (choosing the port, the environment and the database settings) and 
then calls docker compose for you. Running docker compose on its own stops 
with a message telling you the same thing.

Once the endpoint has been configured, `docker compose up` works as usual - or use option 4) of the script, which restarts your last configuration.

Using the default configuration the service is accesible at http://localhost:57075

File `src/main/resources/application.properties` comes with default (testing) values to get started. In this file you can customize the options for your organisation. Do not worry, the installer does it for you. You can see the process in the section [customize your installation for development or production](./docs/customize_your_installation_for_development_or_production.md),

### Docker with devel version of OEAPI

If you want to test the latest updates, you may prefer to try the development version of the app. In that case, the steps would be:

```bash

# git clone -b devel git@github.com/open-education-api/oeapi-endpoint-quickstart.git

git clone -b devel https://github.com/open-education-api/oeapi-endpoint-quickstart.git

cd oeapi-endpoint-quickstart 

./start_oeapi.sh   # And select option 1)  (try and test) 


```
(The application might restart several times at startup waiting to MySQL to be up)

At installation, start it with `./start_oeapi.sh`, not with `docker compose up` 
directly. 
A freshly cloned checkout has no `.env` and no `config/` directory: the script 
creates both (choosing the port, the environment and the database settings) and 
then calls docker compose for you. Running docker compose on its own stops 
with a message telling you the same thing.

Please note that this is a development version, not intended for production use. It may be unstable, inconsistent, or incomplete

### Running it as a jar

In this case, you should build the JAR file from the source code using the IDE of your choice (e.g., NetBeans, Eclipse, etc.) or on the command line.

Before building the JAR, make sure to review the file located at _src/main/resources/application.properties_ and configure the datasource settings to point to your desired DBMS.

Once you have the JAR file, you can start your endpoint as 

```bash

nohup java -jar oeapi-qs.jar &

# (if jar is tagged with version, change accordingly)

```

Alternatively, you can provide a single external configuration file that overrides the internal _application.properties_. Do not name your file application.properties unless you want the internal file to be used as a fallback when yours is not found

```bash

export SPRING_CONFIG_LOCATION=./myOrg.properties
nohup java -jar oeapi_qs.jar > myOrg.log 2>&1 &

```

More details can be found here ["Installing the Quickstart as a Microservice Using the JAR File (Without Docker)"](docs/quickstart_as_microservice_using_jar.md)


## Database Backend

#### When deployed as a docker component

If deployed in a Docker container, the setup will handle everything for you. It will start a MySQL server and automatically create all the necessary tables.

#### When deployed manually

Alternatively, if you prefer to deploy the application manually and run it as a JAR file, you need to configure the database connection parameters before building it. Specify the DBMS and database details in `src/main/resources/application.properties`. The application will then create all the necessary tables the first time it starts.

  

## Entering data?

The data is meant to be dealt using JSONs. This endpoint is designed to be used and mantained without the need of knowing the internals of the database backend (unless you want to) If you do not want to 'talk' JSON with your Endpoint, you can feed it using HTML Forms, using a CMS, etc.  You could find more instructions later in this page.


## Security

In this implementation, the OEAPI endpoint can be updated using REST calls (e.g., by sending a JSON object via POST or PUT). This greatly simplifies adding or removing a course, as there’s no need to understand the internal database structure used by OEAPI or how to update it directly.
Nevertheless, to prevent unwanted or unauthorized updates, the endpoint must be secured. You can learn more about how to do this in the section dedicated to [security](docs/security.md) .  


## Loading your own institutional data

  

### Overview for the impatient

The best way to understand how it works and learn what is required to load your data is to perform a small test with simple data.

Before proceeding, it’s important to note that certain relationships must exist among the data you load.

The most fundamental relationship is that a course must belong to a programme (e.g., degree, master’s programme), and a programme should belong to an organisation (e.g., university, learning center).
  

```mermaid

graph LR

A[Organisation] -- has --> B((Programme))

B -- has --> C(course a)

B -- has --> D(course b)
  
```

At src/main/resources you can find a sample JSONs of them for you try. The order you should follow is:
  
1. Load the organisation
```bash

curl -v -H "Content-Type: application/json" -d @src/main/resources/1-Organisation.json http://localhost:57075/organisations

```
2. Load the programme
```bash

curl -v -H "Content-Type: application/json" -d @src/main/resources/2-Programme.json http://localhost:57075/programmes

```
3. Load the course

```bash

curl -v -H "Content-Type: application/json" -d @src/main/resources/3-Course.json http://localhost:57075/courses

```

4. Load the course offering

```bash

curl -v -H "Content-Type: application/json" -d @src/main/resources/4-Offering.json http://localhost:57075/course-offerings

```
   
# How to load your own data in detail
    
In short, the OEAPI specification only defines how to retrieve data from the endpoint. It is up to each adopter of the specification to decide how the endpoint gathers course information. However, in this implementation, we’ve chosen to extend its functionality to make it easier for you to provide your data to the endpoint.

There are several possible ways for the endpoint to access course data:


###  1. Manually sending a JSON

The mininal (manual) way of putting a course in the OEAPI endpoint is doing a POST request to /courses with the course in json format. It can be done with any tool that makes REST request. It can POSTMAN, HTTPIE, etc. HTTPIE ( [https://httpie.io/](https://httpie.io/) ) is a good option if you want to use it locally without interacting with an external service in the cloud
  
### 2. Using a CMS or a Form  

It is not complicated to create a form like the image below that push a course to your OEAPI endpoint. It can be ported or used in any CMS of your taste


```html

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Course Submission Form</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
</head>
<body class="container mt-5">
    <h2 class="mb-4">Submit a New Course</h2>
    <form id="courseForm" class="needs-validation" novalidate>
        <div class="mb-3">
            <label class="form-label">Course Code</label>
            <input type="text" id="code" class="form-control" required>
        </div>
        <div class="mb-3">
            <label class="form-label">Course Name</label>
            <input type="text" id="name" class="form-control" required>
        </div>
        <div class="mb-3">
            <label class="form-label">Description</label>
            <textarea id="description" class="form-control" rows="3" required></textarea>
        </div>
        <div class="mb-3">
            <label class="form-label">Abbreviation</label>
            <input type="text" id="abbreviation" class="form-control" required>
        </div>
        <div class="mb-3">
            <label class="form-label">Teaching Language (3 characters, ISO 639-2)</label>
            <input type="text" id="language" class="form-control" required>
        </div>
        <div class="mb-3">
            <label class="form-label">Level</label>
            <select id="level" class="form-select" required>
                <option value="bachelor">Bachelor</option>
                <option value="master">Master</option>
            </select>
        </div>
        <button type="submit" class="btn btn-primary">Submit</button>
    </form>
    
    <div id="message" class="mt-3"></div>
    
    <script>
        document.getElementById('courseForm').addEventListener('submit', async function(event) {
            event.preventDefault();
            
            const courseData = {
                primaryCode: {
                    codeType: "identifier",
                    code: document.getElementById('code').value
                },
                name: [{ language: "en-GB", value: document.getElementById('name').value }],
                description: [{ language: "en-GB", value: document.getElementById('description').value }],
                abbreviation: document.getElementById('abbreviation').value,
                teachingLanguages: [document.getElementById('language').value],
                level: document.getElementById('level').value
            };
            
            try {
                const response = await fetch('http://localhost:57075/courses', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(courseData)
                });
                
                if (response.ok) {
                    document.getElementById('message').innerHTML = '<div class="alert alert-success">Course submitted successfully!</div>';
                    document.getElementById('courseForm').reset();
                } else {
                    document.getElementById('message').innerHTML = '<div class="alert alert-danger">Failed to submit course.</div>';
                }
            } catch (error) {
                document.getElementById('message').innerHTML = '<div class="alert alert-danger">Error: ' + error.message + '</div>';
            }
        });
    </script>
</body>
</html>
```

### 3. Automated data retrieval from the university's academic management system.  

 Course data is read directly from the institutional ERP and sent in JSON format to the OEAPI.

### 4. Using the tiny dashboard of the endpoint
The endpoint has a tiny dashboard that allows to put any course directly to your endpoint ( http://your-endpoint-url/oeapi-td.html )

### 5. Other approaches

Any other methods, depending on institutional needs

#### Which option would be used or is the best choice? Probably, it would be a mix.

For degrees and master's programmes, the most likely way would be using option 3. However, for less formal courses—such as BIPs, microcredentials, and similar programmes—a form-based frontend (within a CMS or similar system) would probably be more suitable.  
  
Regardless of the approach, all options ultimately come down to one simple action: sending a standardized JSON to your OEAPI. This allows us to share our tools for loading courses with other universities, even if we don't have the same infrastructure (servers, databases, etc.).

### 6. Default consumers

Add default consumers lists to the course and offering entities add to following to application properties:

- `quickdashboard.config.ooapiDefaultCourseConsumersJsonFile`
- `quickdashboard.config.ooapiDefaultOfferingConsumersJsonFile`

For examples see [course-consumers.json](./examples/course-consumers.json) and [offering-consumers.json](./examples/offering-consumers.json).

# How to see what your Endpoint holds

The "right way" should be using a tool for testing APIs like HTTPie, Postman, etc. and follow the spec to interact with it.

A small built‑in frontend is included to help you view and check the data in your OEAPI instance. You can access it at:
http://localhost:57075/oeapi-td.html

There is also an alternative frontend, made by SURFnet, but not specific to SURFnet, or Dutch institutes. It is a SPA which allows creating, viewing and editing persons, academic sessions, organisations, programmes, courses and offerings. You can access it at http://localhost:57075/surfView.html. It uses the Spring API and respects the security mode defined in application.properties.


# Configuration

The following environment variables can be use to change the behavior of this application:

- `SERVER_PORT`

  HTTP port the application is served on.  Default value:  57075.

- `SPRING_DATASOURCE_URL`

  JDBC URL to the database.

- `SPRING_DATASOURCE_DRIVER_CLASS_NAME`

  Class name of JDBC driver (default value: `com.mysql.cj.jdbc.Driver`), make sure to add the dependency to the [pom.xml file](./pom.xml) when changing this.  Note that the MariaDB driver is already included (use `org.mariadb.jdbc.Driver` here for that).

- `SPRING_DATASOURCE_USERNAME`

  Database user name.

- `SPRING_DATASOURCE_PASSWORD`

  Database user password.

Note: all defaults (and more properties) are defined in [application.properties](./src/main/resources/application.properties).

# Development

## Running tests

The test suite needs a database to run.  Use the following docker invocation to start MySQL or us another method.

```sh
docker run -p 3306:3306 \
    -e MYSQL_ROOT_PASSWORD=x \
    -e MYSQL_DATABASE=oeapi_qs \
    -e MYSQL_USER=oeapi_qs \
    -e MYSQL_PASSWORD=oeapi_qs \
    docker.io/mysql
```

The tests are skipped by default and we need to override the configured datasource URL:

```sh
mvn \
    -DskipTests=false \
    -Dspring.datasource.url='jdbc:mysql://localhost/oeapi_qs' \
    test
```

As described in [Running it as a jar](#running-it-as-a-jar) you'll probably need the following to run the tests:

```sh
export JDK_JAVA_OPTIONS='--add-opens java.base/java.lang=ALL-UNNAMED --enable-native-access=ALL-UNNAMED'
```

# Other

## Additional API calls intended to support the frontend (not part of the specification)

The quickstart includes several API calls designed to support frontend development. Most of these calls are intended to provide the frontend with valid or allowed values for certain enumerations (such as mode of delivery, fields of study, etc.).

This approach allows frontend selectors to be populated dynamically with values provided by the endpoint, rather than hard-coding them in the frontend itself. It also simplifies maintenance, since values can be added, corrected, or updated on the backend without requiring frontend changes.

Detailed info can be found [here](docs/additional_apis.md)

### Consumers

Per resource the endpoint keeps the data of every consumer (rio, eduxchange…). As OEAPI v6
requires, a response carries a single `consumer` object, and only when it is asked for:
`GET /courses/{id}?consumer=rio` (or the `consumer` of the `Accept` header). Without it no
consumer data is returned. A write with a single `consumer` updates that consumer and keeps
the others. List the consumers you serve in `ooapi.metadata.supported-consumers` (see
`application.properties`) so they appear in `GET /`.

### Endpoints outside the OEAPI v6 specification

The endpoint serves the v6 resources described by the specification. Besides them it keeps a few
implementation specific operations. Consumers of the OEAPI contract should not rely on them.
`GET /` lists in `supportedOperations` every GET, PUT, PATCH and POST served on an OEAPI path, so
extension writes such as `POST /courses` appear there too; `DELETE`, `/loadbyjson` and the
infrastructure paths do not.

| Kind | Operations | Used by |
|---|---|---|
| Quickstart infrastructure | `/auth/*`, `/admin/users`, `/admin/roles`, `/health`, `/_quickdashboard_config.json`, `/enumerator`, `/fieldsofstudy` | login, user administration, dashboard |
| Writes the specification does not define | `POST` on `/courses`, `/programmes`, `/organisations`, `/academic-sessions`, `/learning-components`, `/rooms`, `/buildings`, `/groups`, `/course-offerings`, `/programme-offerings`, `/learning-component-offerings`, `/test-components`, `/test-component-offerings`; `PUT` on `/courses/{id}`, `/programmes/{id}`, `/academic-sessions/{id}`, `/learning-components/{id}`, `/test-components/{id}`; `DELETE` on most resources (offering associations and test component offering association attempts included) | dashboard, data loading, tests |
| Consumer data | `?consumer=all` returns the stored `consumers` list instead of the single v6 `consumer`; a `consumers` list in a write body replaces the stored list | dashboard, data loading, KOM test |
| Learning outcome writes | `POST /learning-outcomes`, `PUT` and `DELETE /learning-outcomes/{id}`; v5 style inline `learningOutcomes` texts on programmes, courses and learning components are turned into learning outcome resources | dashboard, legacy forms |
| Test attempts | `PATCH /test-component-offering-associations-attempt/{id}` with attempt properties (v6 only takes a `Result`) merges them into the attempt; `GET /test-component-offering-associations/{id}/url` returns the `link` of the test component offering, as the quickstart has no testing tool | dashboard, tests |
| Bulk loading | `POST /{resource}/loadbyjson` (organisations, programmes, courses, learning-components, academic-sessions, persons, groups, rooms, buildings) | data loading |

In v6 the writable resources are organisations, persons and groups (`PUT`), persons (`POST`) and
the offering and association resources (`PUT`, `PATCH`).
