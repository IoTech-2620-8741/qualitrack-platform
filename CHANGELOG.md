# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [3.1.0] - 2026-12-01

### Changed

- Equipment (equipment): the user chooses the Edge Gateway that serves each IoT device among the Edge Gateways of its environment, with `PUT /laboratories/{laboratoryId}/environments/{environmentId}/iot-devices/{deviceId}/edge-gateway` (`{"edgeGatewayId": 30}`), and leaves it without one with `DELETE` on the same path. Any Edge Gateway takes devices while it serves fewer than 15 (409 beyond that): the first one no longer has to be full before the next one receives devices. Before, the platform gave the operational Gateways of an environment its devices in order of identifier, 15 each, so a second Edge of the environment received none while the first one had room. `GET /edge-gateways/{deviceId}/iot-devices`, the telemetry, profile and actuation routes of the Edge and the coverage of the environment now follow the chosen Gateway, and the equipment resources return `edgeGatewayId`. A device that moves to another environment, or whose Gateway moves, is left without a Gateway; the devices of a Gateway that is not operational have no Gateway until it is operational again or another one is chosen. **Add the nullable column `equipment.edge_gateway_id` (BIGINT) to the production database before this release is deployed, and fill it with the assignment of today** (the local migration `2026-12-01-01-iot-device-edge-gateway.sql` does both, so no running Edge loses a device); with `ddl-auto=update` the column is created empty.

## [3.0.0] - 2026-11-30

The version of the final delivery of QualiTrack. A major version by decision of the team: the code, the API and the
database are the same as in 2.2.1, so a deployment of 2.2.1 updates to it without changes.

### Changed

- Release: version 3.0.0 marks the final delivery of the platform; nothing changes since 2.2.1.

## [2.2.1] - 2026-11-30

### Fixed

- Shared (shared): an alert that recurred could not be saved, and the telemetry of the Edge Gateway was answered with 500 while the Edge retried its pending readings: Hibernate had created every enum column with a CHECK constraint on its values, which `ddl-auto` never updates, so `DEVIATION_ALERT_RECURRED` and `ALERT_RECURRED` of 2.2.0 were refused. `QualiTrackMySQLDialect`, the dialect of the application, and the one of the tests create no such constraint. **Drop the CHECK constraints of the enum columns of every database created before** (the local migration `2026-11-30-01-drop-enum-check-constraints.sql` does it) (#52).

## [2.2.0] - 2026-11-28

### Added

- Compliance & Alerting (ca): a deviation that joins an open alert after its condition returned to normal recurs the alert: it is recorded as `DEVIATION_ALERT_RECURRED`, notified as `ALERT_RECURRED` with the severity and value of the new deviation (e-mailed when critical, like an opening) and audited by RA. Before, the staff was not told again and the alert kept showing the value it was opened with (#49).

- Compliance & Alerting (ca): the alerts keep the value of their latest deviation, returned as `lastRecordedValue` beside `lastDetectedAt`; the e-mail notice of a critical alert shows the latest deviation. **Add the nullable column `deviation_alerts.last_recorded_value` (DOUBLE) to the production database before this release is deployed**; with `ddl-auto=update` it is created empty (#49).

- IAM (iam): `POST /laboratories/{laboratoryId}/edge-gateways/{equipmentId}/api-key/rotations` replaces the API key of an Edge Gateway that already has one, for example when the station lost it. The new key is returned once and the previous one stops working at once; 409 when the Gateway has no key yet (#49).

- Equipment (equipment) and Payments & Subscriptions (subscription): registering an environmental device or a container monitor beyond the allowance of the active plan (Standard Lab: 5, Enterprise: unlimited) answers 409. Process equipment and Edge Gateways are not counted, and the devices registered before keep working. Equipment reads the allowance through its ACL service from `SubscriptionContextFacade.getActiveEquipmentLimit` (#49).

### Fixed

- IAM (iam): an Edge Gateway with a valid API key that is not operational or not located in an environment got 401 `Invalid Edge Gateway credentials`. It now gets 403 `EDGE_GATEWAY_NOT_ALLOWED` with the reason, for example its `MAINTENANCE` status; an unknown Gateway or a wrong key still gets 401 (#49).

- Tracking & Telemetry (tracking): saving an empty set of thresholds created a profile version without thresholds, which the devices ignore while they keep applying the previous one. The thresholds of an environment or a container monitor now need at least one, or they are refused with 400 (#49).

## [2.1.1] - 2026-11-26

### Fixed

- Reporting & Audit (ra): the audit log of a batch (`GET /batches/{batchId}/audit-logs`) also lists the raw material the batch consumed, oldest first. The consumptions were already recorded as `RAW_MATERIAL_USAGE` entries of the batch, but the log only read the `BATCH` ones (#46).

- Reporting & Audit (ra): Javadoc that did not match the code: the handler of resolved alerts, the batch report endpoint, the conversion of report errors and two Laboratory audit handlers (#46).

## [2.1.0] - 2026-11-24

### Added

- Tracking & Telemetry (tracking): the environmental device also reports LUMINOSITY (lux), through the Edge Gateway or the environment, and the environment accepts thresholds for it. The container monitor does not change (#43).

## [2.0.0] - 2026-11-15

### Changed

- Reporting & Audit (ra): the controllers, services, event handlers, PDF renderers and persistence classes have Javadoc. The API does not change (#40).

## [1.2.0] - 2026-11-13

### Added

- Equipment (equipment) and IAM (iam): an Edge Gateway is registered as equipment of the laboratory with `POST /laboratories/{laboratoryId}/edge-gateways`, located in an environment like any equipment, and receives its API key once from `POST /laboratories/{laboratoryId}/edge-gateways/{equipmentId}/api-key`. The Edge authenticates with its identifier and the `X-API-Key` header, and reads its IoT devices from `GET /edge-gateways/{deviceId}/iot-devices` (#30).

- Tracking & Telemetry (tracking): telemetry, device profiles and actuation results synchronized by an authenticated Edge Gateway (#30).

- Equipment (equipment): an Edge Gateway serves 15 IoT devices at most. The devices of an environment are distributed among its Gateways by identifier, like a queue (20 devices and two Gateways: 15 and 5), without the user linking each device to a Gateway. `GET /laboratories/{laboratoryId}/environments/{environmentId}/edge-gateway-coverage` tells how many devices each Gateway serves and how many are left without one (#31).

- IAM (iam): `GET /laboratories/{laboratoryId}/edge-gateways/{equipmentId}/api-key` tells whether the Gateway already has an API key, without returning it (#31).

- Equipment (equipment): tests for the distribution of devices among Edge Gateways, the device registry read with an API key, the coverage of an environment and the API key status (#31).

- Compliance & Alerting (ca): tests for the lifecycle of a deviation alert and for the commands that create, acknowledge and resolve it (#33).

- Release: the production database keeps `ddl-auto=none`, so the table of the Edge Gateway API keys and the two indexes of the deviation alerts are not created by the platform. **Create them on the production database before this release is deployed** (#34).

### Changed

- Equipment (equipment): `GET /edge-gateways/{deviceId}/iot-devices` answers only the devices the Gateway serves (15 at most) instead of every device of its environment, and reads them with the environment query instead of filtering the laboratory. The response does not change (#31).

- Equipment (equipment): an environment admits several Edge Gateways. Locating a second Gateway in an environment no longer answers 409; the devices beyond the first 15 go to the next Gateway (#31).

- Equipment (equipment): only operational Edge Gateways receive devices. A Gateway in maintenance or out of service serves none, so another operational Gateway of the environment takes its devices, or the coverage counts them without a Gateway (#34).

- Compliance & Alerting (ca): compliance events and alert dates come from the shared clock, the deviation alerts have indexes for the open incident of a device and for the alerts of an environment, and the controllers document their responses in Swagger (#33).

- IAM (iam): the API key and authentication services read the Edge Gateways through `IamExternalEquipmentService`, the anti-corruption service of IAM, instead of the Equipment facade (#34).

- Tracking & Telemetry (tracking): the telemetry, profile and actuation endpoints, those of the Edge Gateway included, document their fields, examples and responses in Swagger, and the tracking classes have Javadoc. The API does not change (#36).

### Fixed

- Tracking & Telemetry (tracking): an Edge Gateway synchronizes telemetry, actuation results and profiles only for the devices it serves; a device of the environment that another Gateway serves is refused with 403 (#34).

- Compliance & Alerting (ca): a deviation event with invalid data is logged and ignored instead of failing the reading Tracking is storing, and a resolution note longer than 500 characters, a variable longer than 100 or a unit longer than 20 are refused (#33).

### Removed

- The Swagger `@Tag` annotations of ten controllers, which the root resource tags always replaced; the Swagger groups do not change (#34).

## [1.1.0] - 2026-11-09

### Added

- CHANGELOG.md with the history of the platform since version 0.1.0 (#11).

- LICENSE.md with the QualiTrack Proprietary Software License; `pom.xml` and the README refer to it (#11).

- `.env.example` with the environment variables of the API and example values (#17).

- Product Batch (batch), Equipment (equipment), Laboratory (laboratory) and Compliance & Alerting (ca): their facades share the batches and recorded material uses, the laboratory equipment and the equipment log, the laboratory name, and the alerts of a batch or a set of devices (#12).

- Shared (shared): error responses in Spanish for `Accept-Language: es`, with the details kept; English responses do not change (#16).

- Product Batch (batch): tests for the batch list of the laboratory, the validation of batch, release and rejection requests, the rejection kept in the traceability, the batch commands, and the creation, release, rejection and storage of a batch (#23).

- Equipment (equipment): `GET /laboratories/{laboratoryId}/environments/{environmentId}/equipments` lists the equipment located in one environment, and `?iot=true` keeps only its IoT devices, so the Edge of the environment reads its own nodes instead of the devices of the whole laboratory; an environment of another laboratory, or one that does not exist, is refused with 403. The laboratory list does not change (#25).

- Equipment (equipment): Javadoc for the value objects, persistence converters, status change repository and tenant lookup that did not have it (#25).

### Changed

- Reporting & Audit (ra): the batch report, the equipment log report and the operational counts of the indicators read the other bounded contexts through their facades instead of their repositories (#12).

- Product Batch (batch), Inventory (inventory), Laboratory (laboratory), Payments & Subscriptions (subscription), Tracking & Telemetry (tracking) and Reporting & Audit (ra): the facades of other bounded contexts are called only from their ACL services, which translate the answers into their own model (`LegacyRawMaterial`, `MonitoredDevice`, `ReportEnvironment`) (#13).

- Product Batch (batch) and Inventory (inventory): Product Batch locks and checks the batch before Inventory consumes a lot, so Inventory no longer calls Product Batch (#14).

- Profile (profile) and Laboratory (laboratory): Profile renames the staff member of the account through the Laboratory facade instead of Laboratory listening to the profile event (#14).

- IAM (iam): the onboarding reads the subscription access through its own ACL service (`AccountSubscription`) and no longer asks Laboratory whether the laboratory of the account exists (#15).

- Compliance & Alerting (ca), IAM (iam), Profile (profile) and Payments & Subscriptions (subscription): their facades are interfaces implemented in `application/acl`, like the rest of the bounded contexts; `hasActivePlan` takes the plan code as text (#16).

- Reporting & Audit (ra): its event handlers record through the audit command service, and its facade takes the audit action as text (#16).

- IAM (iam), Laboratory (laboratory) and Payments & Subscriptions (subscription): the controllers read the authenticated user through the shared `CurrentUser` port instead of IAM internals (#16).

- Inventory (inventory) and Laboratory (laboratory): the legacy import and the laboratory onboarding return a `Result`; the JPA entities of Inventory are named `*PersistenceEntity` (#16).

- Tests: organized in the package of the bounded context and layer they cover; the shared helpers are in the `testing` package (#18).

- Product Batch (batch): the API documentation of the laboratory batch list describes its response, the 400 answered when the laboratory identifier is not a number and the 403 answered for another laboratory (#23).

- Inventory (inventory): the stock summaries of one request share a single reference date, and the repository, query service, commands and aggregates of Inventory have Javadoc (#22, #24).

### Removed

- Laboratory (laboratory) and Compliance & Alerting (ca): the unused compliance ACL service of Laboratory and the low stock method of the CA facade; the low stock reaches CA through its integration event (#14).

### Fixed

- Identity & Access (iam): the password recovery is locked while a wrong code is counted, so wrong codes sent at the same time can no longer exceed the limit of 5 attempts (#19).

- Shared (shared): the REST API integration tests use their own RUC range, so they no longer collide with the profile tests depending on the order the test classes run in (#21).

- Payments & Subscriptions (subscription): the payment of each renewal reaches the payment history. Stripe charges every period after the first through an invoice, and only the payment of the checkout was recorded; `invoice.paid` now records each renewal once per invoice, dated when Stripe was paid (#27).

## [1.0.1] - 2026-10-08

### Changed

- CORS and front-end URL of the production profile now point to the Firebase Hosting site `qualitrack-iotech.web.app` (#8).

### Added

- README.md describing the platform, its bounded contexts, configuration, deployment and branching (#10).

## [1.0.0] - 2026-10-07

### Added

- CI: every pull request to `develop` and `main` runs the Maven tests (#2).

- CD: every push to `main` runs the tests, builds the Docker image on the runner, pushes it to Azure Container Registry and updates the Azure Container App (#2, #4, #6).

### Fixed

- Tests compute today's date in Lima time, so they no longer depend on the time zone of the machine (#1).

## [0.13.2] - 2026-10-05

### Fixed

- Product Batch (batch): the first raw material consumption moves a pending batch to in progress, so it counts as a batch in production.

## [0.13.0] - 2026-10-04

### Added

- Payments & Subscriptions (subscription): the subscription plans (Standard Lab and Enterprise, monthly and yearly) are created at startup when the database has none, without overwriting existing plans.

## [0.12.0] - 2026-10-04

### Added

- Profile (profile): new bounded context with the personal data and photo of each user; quality managers can see the profile of their staff.

- Compliance & Alerting (ca): in-app notifications of alerts and batch decisions, and e-mail of critical alerts according to the preferences of each user.

- IAM (iam): users can change the username and e-mail of their account.

### Fixed

- Compliance & Alerting (ca): critical alert e-mails show the detection time in Peru time.

## [0.11.0] - 2026-10-04

### Added

- IAM (iam): account e-mail and password recovery with a six-digit code sent by e-mail; sign-up requires a unique e-mail and the password policy.

- Shared (shared): transactional e-mail through Resend, with SMTP as fallback.

- Payments & Subscriptions (subscription): cancelling the renewal keeps access until the current period ends.

## [0.10.0] - 2026-10-04

### Added

- Reporting & Audit (ra): environmental indicators per period (time in range weighted by the time between readings) and the inventory report of a laboratory or an environment.

- Anti-corruption layers that expose environment readings, alerts, inventory and traceability to Reporting & Audit.

### Removed

- Reporting & Audit (ra): stored KPI dashboards and deviation trends; indicators are calculated on request.

## [0.9.0] - 2026-10-04

### Added

- Compliance & Alerting (ca): one alert per incident of an environment or container; new deviations of the same device and variable join the open alert, and its severity only rises.

- Tracking & Telemetry (tracking): returns to normal are reported and device actions are exposed.

- Reporting & Audit (ra): the escalation of a deviation alert is audited.

## [0.8.0] - 2026-10-04

### Added

- Inventory (inventory) and Product Batch (batch): raw material lots and product batches are stored in monitored containers.

- Reporting & Audit (ra): the container where a product batch is stored is audited.

## [0.7.0] - 2026-10-03

### Added

- Tracking & Telemetry (tracking): environmental profiles with normal and critical ranges per environment and container monitor, readings and actuation events.

### Changed

- REST API reviewed in every bounded context: actions and sub-resources use POST, created resources answer 201 with their location, and resources that depend on a laboratory are nested under it.

### Fixed

- Shared (shared): unknown routes answer 404 and unsupported methods 405.

## [0.6.0] - 2026-10-03

### Added

- Laboratory (laboratory) and IAM (iam): quality managers register operators and auditors with their own sign-in account; credentials are e-mailed or shown once, and auditors only consult.

## [0.5.0] - 2026-10-03

### Added

- Equipment (equipment): equipment and IoT devices per laboratory and environment, status changes and maintenance records.

- Tracking & Telemetry (tracking): whether an IoT device is communicating (TS41).

## [0.4.0] - 2026-10-02

### Added

- Product Batch (batch): pharmaceutical products per environment, batches under their product, raw material usages, equipment and staff taking part in a batch, and its traceability.

## [0.3.0] - 2026-10-02

### Added

- Laboratory (laboratory): environments of a laboratory with their usage, exposed to the other contexts.

- Inventory (inventory): raw materials and lots per environment.

- Shared (shared): created resources return their Location header.

## [0.2.0] - 2026-09-13

### Added

- Inventory (inventory): catalog, reviewed receipts and atomic stock consumption.

## [0.1.0] - 2026-09-12

### Added

- First version of the platform, organized by bounded context with domain, application, infrastructure and interfaces layers: IAM, Payments & Subscriptions, Laboratory, Equipment, Product Batch, Tracking & Telemetry, Compliance & Alerting and Reporting & Audit, plus the shared kernel.

- JWT authentication, onboarding through a Stripe subscription, PDF reports and architecture diagrams.
