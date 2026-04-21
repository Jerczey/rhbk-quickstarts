user-storage-random: User Storage SPI Random Example
====================================================

Level: Beginner  
Technologies: JavaEE  
Summary: User Storage SPI Random Delay Example  
Target Product: Red Hat build of Keycloak
Source: <https://github.com/redhat-developer/rhbk-quickstarts>  


What is it?
-----------

This quickstart implements two user storage providers using the User Storage SPI.  These providers
are backed by a simple properties file that contains username/password key pairs.  Once you deploy and enable these providers
for a specific realm, you will be able to login to that realm using the users defined in these properties files.  Before
using this example, you should probably read the User Storage SPI chapter of our server developer guide.

The `readonly-property-file-random` provider is hardcoded to look within the `users.properties` file embeded in the deployment jar
of the providers.  This property file, `users.properties` is in the `resources` directory of this project.
There is one user 'tbrady' with a password of 'superbowl'.  You will only be able to add new users to this provider
by editing the properties file and redeploying the provider.  Users loaded by this provider are read-only and cannot be modified
at all.

The `writeable-property-file-random` provider must be configured to point to a property file on disk when you enable it for a realm.
Users loaded from this property file are not read only.  Only username and password are stored in the properties file.  Any additional
attributes you add to the user are stored in federated storage.  This provider also supports adding users at runtime, so you can
add new users in the admin console and they will be created within the property file on disk .

This quickstart adds random authentication delay logic to both providers (`readonly` and `writeable`) in the `isValid` method.
The delay is configurable with the `randomizer.properties` file bundled in the provider JAR.  This is useful for tracing demonstrations
where you want deterministic span names with variable duration.


System Requirements
-------------------

You need to have _Red Hat build of Keycloak_ running. It is recommended to use _Red Hat build of Keycloak_ 24 or later.

All you need to build this project is Java 17 (Java SDK 17) or later and Maven 3.6.3 or later.


Build and Deploy the Quickstart
-------------------------------

To build the provider, run the following maven command:

   ````
   mvn -Pextension clean install -DskipTests=true
   ````

To install the provider, copy the target/user-storage-random-example.jar JAR file to the `providers` directory of the server distribution.

Finally, start the server as follows:

```
kc.[sh|bat] start-dev
```

Random Delay Configuration
--------------------------
The random delay range is configured in:

```
src/main/resources/randomizer.properties
```

Supported properties:

- `delay.min.seconds` (default `3`)
- `delay.max.seconds` (default `6`)

If values are missing or invalid, defaults are used. If `min` is greater than `max`, values are swapped automatically.

Enable the Provider for a Realm
-------------------------------
Login to the _Red Hat build of Keycloak_ Admin Console and got to the User Federation tab.   You should now see your deployed providers in the add-provider list box.
For the `readonly-property-file-random` provider, all you need to do is add the provider and save it as it is hardcoded to point
to the property file that comes with the deployment.  You will be able to login to the account service using the username `tbrady` and password
of `superbowl`.

For the `writeable-property-file-random` provider, you will have to specify a properties file on disk on the configuration page of the provider.
This file can be empty, but it must exist on disk otherwise the provider will fail.
Because this provider implements the UserRegistrationProvider interface, any new user you create in the
admin console or on the registration pages of _Red Hat build of Keycloak_, will be created in the properties file you configured.  If you go
to the Users tab in the Admin Console and create a new user, you'll be able to see the provider in action.  You can also
edit the file yourself to add the username/password pairs you want.

Tracing Notes
-------------
When tracing is enabled on Red Hat build of Keycloak, login traces include spans emitted by this quickstart. The random delay appears as:

- `user-storage.isValid.random-delay`

You should also see the surrounding validation spans:

- `user-storage.isValid`
- `user-storage.isValid.check-input`
- `user-storage.isValid.lookup-password`
- `user-storage.isValid.compare-password`

The random delay span includes:

- `delay.seconds`
- `delay.millis`

Demo Script
-----------
Use the following flow to demonstrate random authentication delay with tracing enabled:

1. Build the quickstart module:

```
mvn -Dextension -pl extension/user-storage-random -am clean package
```

2. Copy the provider JAR to your server:

```
cp extension/user-storage-random/target/user-storage-random-example.jar /opt/MW/keycloak/rhbk-26.4.11/providers/
```

3. Rebuild server configuration:

```
/opt/MW/keycloak/rhbk-26.4.11/bin/kc.sh build
```

4. Start (or restart) the server:

```
/opt/MW/keycloak/rhbk-26.4.11/bin/kc.sh start-dev
```

5. In Admin Console, add one of these providers under `User Federation`:

- `readonly-property-file-random`
- `writeable-property-file-random`

6. Execute a login flow using a user backed by the provider (for example `tbrady/superbowl`).

7. Open Jaeger and inspect the login trace. Confirm the span:

- `user-storage.isValid.random-delay`

8. Verify delay attributes:

- `delay.seconds` should vary between configured min/max values
- `delay.millis` should match the effective sleep duration

9. (Optional) Tune delay range in `src/main/resources/randomizer.properties`, rebuild, redeploy, and repeat.

Demo Environment (Jaeger with Podman)
-------------------------------------
For a local demo environment, you can run Jaeger all-in-one with Podman:

```
podman run --name jaeger -p 16686:16686 -p 4317:4317 -p 4318:4318 jaegertracing/all-in-one
```

Then start Red Hat build of Keycloak in dev mode with tracing enabled:

```
./kc.sh start-dev --tracing-enabled=true --features=opentelemetry --tracing-endpoint=http://localhost:4317
```

Open Jaeger UI at:

- `http://localhost:16686`

References
----------
- Red Hat build of Keycloak Observability Guide (Tracing): <https://docs.redhat.com/en/documentation/red_hat_build_of_keycloak/26.4/html/observability_guide/tracing->

Disable user profile attributes
-------------------------------
Because the user-storage providers in this application use just attribute `username`, it may be needed to disable attributes `email`, `firstName` and `lastname` in the user-profile configuration
to not be required or even visible. After login to admin console, you can go to tab `Realm settings` -> tab `User Profile` -> Click to requested attribute (like EG. `email`) and uncheck `Permissions`
for `User` for both `edit` and `view`. This step is not needed in `master` realm, but may be needed in any other realm as attributes `email`, `firstName`, `lastname` and visible and required by default. 


Integration test of the Quickstart
----------------------------------

1. Make sure you have an _Red Hat build of Keycloak_ server running with an admin user in the `master` realm or use the provided docker image. Your _Red Hat build of Keycloak_ should be listening on `http://localhost:8180`. You can archive this by running:

```
./kc.sh start-dev --http-port=8180
```

2. You need to have Chrome browser installed and updated to the latest version. See [README](../../README.md#chrome-driver-version) for additional details.
3. Run `mvn clean install -Pextension`

More Information
----------------
This particular example is discussed in detail in the User Storage SPI chapter of the server developer guide.  Each line of code is dissected
to show you how the User Storage SPI works.
