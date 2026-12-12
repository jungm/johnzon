title=Security
description=Report a potential vulnerability privately or find published Johnzon advisories.
type=page
status=published
~~~~~~
<!--
  Licensed to the Apache Software Foundation (ASF) under one
  or more contributor license agreements.  See the NOTICE file
  distributed with this work for additional information
  regarding copyright ownership.  The ASF licenses this file
  to you under the Apache License, Version 2.0 (the
  "License"); you may not use this file except in compliance
  with the License.  You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

  Unless required by applicable law or agreed to in writing,
  software distributed under the License is distributed on an
  "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
  KIND, either express or implied.  See the License for the
  specific language governing permissions and limitations
  under the License.
-->

## Reporting a vulnerability

Send a private email to [security@apache.org](mailto:security@apache.org).
Use plain text and send a separate message for each issue. Include the affected
Johnzon version and the steps to reproduce the problem. Keep details off public
trackers and mailing lists while the [Apache Security Team](https://www.apache.org/security/)
reviews your report.

For published issues, check the [Johnzon security advisories](https://security.apache.org/projects/johnzon/).
Ask about patches or configuration on the [developer mailing list](/community/).
Report other bugs in [Jira](https://issues.apache.org/jira/browse/JOHNZON).

## Hardening notes

### BigInteger and BigDecimal

Converting a `BigDecimal` with an extreme scale to a `BigInteger` can consume
substantial CPU time. Limit the range and scale of numbers you accept. If you
need to validate very large values before conversion, read them as strings first.
Use a bounded numeric type such as `long` when it covers the range you need.

### Deserializing java.lang.Class

A class name in untrusted JSON could determine which class the application loads.
Johnzon leaves `ClassConverter` disabled by default. If you enable it, restrict
the [allowed class names](/docs/mapper/#mapping-javalangclass) to the ones your
application needs.
