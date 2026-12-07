workspace "AuditLog Lab" "C4 system and dynamic views for the local seminar experiment." {
    model {
        participant = person "Seminar participant" "A member of the three-person team who runs and presents the experiment."

        auditLogLab = softwareSystem "AuditLog Lab" "A local, in-memory Java seminar experiment for audit-output regression testing." {
            experimentRunner = container "Experiment runner" "Runs the same JUnit suite in baseline, regression, and fixed states; captures outputs; archives reports; validates results; generates seminar artifacts." "PowerShell / POSIX shell + Maven"
            labJvm = container "Lab test JVM" "Runs JUnit tests and fictional account operations in memory. No real authentication, authorization, accounts, or network service." "Java 17 / JUnit 5" {
                tests = component "JUnit scenarios" "Stable SR-01..SR-06 tests that invoke operations and assert on rendered sink text." "JUnit 5"
                service = component "Account operations service" "Simulates sign-in outcomes and harmless profile preference updates; emits one event per completed operation." "Java"
                fixtures = component "In-memory account fixtures" "Deterministic fictional credentials and preference state." "Java collections"
                formatter = component "Audit formatter" "Builds rendered output from an explicit allowlist: event type, outcome, and request ID." "Java"
                faultInjector = component "Regression-only test fixture" "Appends synthetic password and token markers to rendered events in regression state only; absent from runnable application behavior." "JUnit test source"
                sink = component "Isolated rendered-text sink" "Temporary-file or in-memory sink inspected by tests; one isolated sink per test." "Java test fixture"
            }
        }

        participant -> experimentRunner "Starts the documented experiment"
        experimentRunner -> labJvm "Invokes the same JUnit suite once per state and captures process output"
        labJvm -> experimentRunner "Returns process status, JUnit XML, and run output"
        experimentRunner -> participant "Provides observed results and evidence paths"

        experimentRunner -> tests "Invokes the stable-ID suite in each state"
        tests -> experimentRunner "Returns per-test outcomes and test-run output"
        tests -> service "Calls sign-in and profile-update operations"
        tests -> fixtures "Supplies deterministic fictional test inputs"
        service -> fixtures "Reads fictional credentials or updates in-memory preference"
        fixtures -> service "Returns credential match or updated preference state"
        service -> formatter "Emits one allowlisted audit event per completed operation"
        formatter -> sink "Writes rendered event text"
        formatter -> faultInjector "Provides rendered event for regression-only injection"
        faultInjector -> sink "Appends synthetic markers before writing rendered text"
        tests -> faultInjector "Uses only for the controlled regression state"
        tests -> sink "Inspects actual rendered text and checks behavior, confidentiality, and usefulness"
        sink -> tests "Returns rendered text to assertions"
    }

    views {
            systemContext auditLogLab "system-context" {
                include participant
                include auditLogLab
                autolayout lr
            }

            container auditLogLab "containers" {
                include participant
                include experimentRunner
                include labJvm
                autolayout lr
            }

            component labJvm "lab-components" {
                include participant
                include experimentRunner
                include labJvm
                include tests
                include service
                include fixtures
                include formatter
                include faultInjector
                include sink
                autolayout lr
            }

            dynamic labJvm "signin-workflow" "Successful and denied sign-ins; SR-01, SR-02, SR-04, and SR-06 check behavior and rendered events." {
                participant -> experimentRunner "Starts the experiment"
                experimentRunner -> tests "Invokes sign-in scenarios"
                tests -> service "Submits valid credentials, then an incorrect password"
                service -> fixtures "Checks fictional in-memory credentials"
                fixtures -> service "Returns match or no match"
                service -> formatter "Returns SUCCESS or DENIED and emits one SIGN_IN event"
                formatter -> sink "Renders event type, outcome, and request ID"
                sink -> tests "Returns rendered text for event and password-marker assertions"
                autolayout lr
            }

            dynamic labJvm "profile-update-workflow" "Preference update with a fake session token; SR-03, SR-05, and SR-06 check mutation and rendered output." {
                participant -> experimentRunner "Starts the experiment"
                experimentRunner -> tests "Invokes the preference-update scenario"
                tests -> service "Submits harmless preference and synthetic token"
                service -> fixtures "Updates fictional preference in memory"
                fixtures -> service "Returns updated preference state"
                service -> formatter "Completes operation and emits one PROFILE_UPDATE event"
                formatter -> sink "Renders event type, outcome, and request ID"
                sink -> tests "Returns rendered text for event and token-marker assertions"
                autolayout lr
            }

            dynamic labJvm "regression-output-workflow" "Controlled fault injection appends synthetic markers after production rendering and before the test sink." {
                participant -> experimentRunner "Starts the regression experiment"
                experimentRunner -> tests "Runs the unchanged tests with test-only fixture wiring"
                tests -> service "Invokes the same fictional operation"
                service -> formatter "Emits the allowlisted event"
                formatter -> faultInjector "Passes rendered event to regression-only fixture"
                faultInjector -> sink "Appends synthetic password/token markers"
                sink -> tests "Returns actual rendered text for assertions"
                autolayout lr
            }

            dynamic auditLogLab "three-state-experiment" "Each process result and report is archived before the next test run can overwrite it." {
                participant -> experimentRunner "Starts one documented experiment"
                experimentRunner -> labJvm "Runs the unchanged suite in baseline state"
                labJvm -> experimentRunner "Returns baseline process result, JUnit XML, and output"
                experimentRunner -> labJvm "Archives baseline evidence, then runs the unchanged suite in regression state"
                labJvm -> experimentRunner "Returns regression process result, JUnit XML, and output"
                experimentRunner -> labJvm "Archives regression evidence, then runs the unchanged suite in fixed state"
                labJvm -> experimentRunner "Returns fixed process result, JUnit XML, and output"
                experimentRunner -> participant "Archives fixed evidence; checks exact IDs, skips, reports, and exit codes; generates results artifacts"
                autolayout lr
            }

            styles {
                element "Person" {
                    background #08427b
                    color #ffffff
                    shape person
                }
                element "Software System" {
                    background #1168bd
                    color #ffffff
                }
                element "Container" {
                    background #438dd5
                    color #ffffff
                }
                element "Component" {
                    background #85bbf0
                    color #000000
                }
            }
        }
}
