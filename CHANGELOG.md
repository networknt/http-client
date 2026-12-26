## Unreleased

- OAuth key lookups now reuse the HTTP client for the configured proxy and HTTP version until client configuration reloads. See [#75](https://github.com/networknt/http-client/issues/75).

- The one-argument `OauthHelper.getTokenFromSamlResult` now sends the SAML bearer grant, SAML assertion and JWT client assertion. See [#74](https://github.com/networknt/http-client/issues/74).

- OAuth token, signing and dereference requests now use the client for their proxy and HTTP version. Reloading client configuration no longer interrupts a request that has already selected a client. See [#71](https://github.com/networknt/http-client/issues/71).

- OAuth introspection now reuses HTTP clients by proxy host, port and HTTP version. Reloading the client configuration replaces the cache. See [light-4j #2917](https://github.com/networknt/light-4j/issues/2917).

## [2.5.1](https://github.com/networknt/http-client/tree/2.5.1) (2026-11-21)

**Commits:**

- upgrade to version 2.5.1 before release in 2.x branch ([a6bc2e2](https://github.com/networknt/http-client/commit/a6bc2e29cad9528a996ccc8401a8b6deffba610f)) (by Steve Hu)
- upgrade logback to 1.6.8 from 1.6.7 ([956936c](https://github.com/networknt/http-client/commit/956936c95dd5745c13f516388c1cc50af8814e12)) (by Steve Hu)
- upgrade logback to 1.6.7 from 1.6.6 ([4e9ddf9](https://github.com/networknt/http-client/commit/4e9ddf9421d7596aaa2b5468adebd8a824d145e0)) (by Steve Hu)
- upgrade maven-version to 2.25.2 from 2.23.0 ([9df2d85](https://github.com/networknt/http-client/commit/9df2d858e4a741b870cbca9f2259ee0aef9e0be1)) (by Steve Hu)
- upgrade maven-surefire to 3.6.1 from 3.6.0 ([d810a00](https://github.com/networknt/http-client/commit/d810a006189ab3c40478d93f7d316bbd94dbee4d)) (by Steve Hu)
- upgrade to version 2.5.1-SNAPSHOT after release in 2.x branch ([cc1a48e](https://github.com/networknt/http-client/commit/cc1a48e905f412e093d0af61636f357e37fe059a)) (by Steve Hu)

## [2.5.0](https://github.com/networknt/http-client/tree/2.5.0) (2026-11-04)

**Commits:**

- upgrade to version 2.5.0 before release in 2.x branch ([4a4faf5](https://github.com/networknt/http-client/commit/4a4faf54d46db714408b732334c74d0f651b82c2)) (by Steve Hu)
- upgrade to version 2.5.0-SNAPSHOT after release in 2.x branch ([186b8dd](https://github.com/networknt/http-client/commit/186b8ddbfb2d02d5d38cbdc4bfdd931a93ad1130)) (by Steve Hu)
- upgrade encoder to 1.6.0 from 1.5.0 ([79fc6eb](https://github.com/networknt/http-client/commit/79fc6eb07903e4c5ef626f82c7e87d11b685a792)) (by Steve Hu)
- upgrade jackson to 2.22.4 from 2.22.3 ([aa07bd3](https://github.com/networknt/http-client/commit/aa07bd3298ae4ba0b92773dd6d30c96407dadd75)) (by Steve Hu)
- upgrade logback to 1.6.6 from 1.6.5 ([fcf5beb](https://github.com/networknt/http-client/commit/fcf5bebd74aeb686734668c77e4b546b71e46a91)) (by Steve Hu)
- \[2.x\] Clear owned TLS password buffers in HttpClientRequest (A20) (#66) ([a6504d1](https://github.com/networknt/http-client/commit/a6504d13c76fb019ceac70defc423505b221ed07)) (by Steve Hu)
- fix(2.x): prevent credential and provider payload disclosure in OAuth logs (#63) ([35d1364](https://github.com/networknt/http-client/commit/35d1364ea01fb9ac0779d0bc3b68b56d312ac356)) (by Steve Hu)
- upgrade maven-version to 2.23.0 from 2.22.0 ([031557f](https://github.com/networknt/http-client/commit/031557fec4e1d8e4978ba936a5def16c40ef54bf)) (by Steve Hu)
- upgrade to version 2.4.2-SNAPSHOT after release in master branch ([c0b3a6b](https://github.com/networknt/http-client/commit/c0b3a6b12f81c8aa12f75d9c8b76f4fb6e49c793)) (by Steve Hu)

## [2.4.1](https://github.com/networknt/http-client/tree/2.4.1) (2026-10-11)

**Commits:**

- upgrade to version 2.4.1 before release in master branch ([cd147e6](https://github.com/networknt/http-client/commit/cd147e69344d05127e75fe456f729a910c452165)) (by Steve Hu)
- upgrade maven-gpg to 3.2.8 from 3.2.7 ([465da24](https://github.com/networknt/http-client/commit/465da24fa9b8181af3189ffa1ca47ce5ba9d1a9e)) (by Steve Hu)
- build: upgrade JUnit to 6.1.3 ([3a439a1](https://github.com/networknt/http-client/commit/3a439a13bcd6472188a483dd8f9b74aa5695dc3c)) (by Steve Hu)
- fixes #56 Make client token-expiry and refresh tests deterministic ([6b5b33a](https://github.com/networknt/http-client/commit/6b5b33a42157724d227e415ffdd9d77ca6d26ec9)) (by Steve Hu)
- upgrade logback to 1.6.5 from 1.6.3 ([56b9cb1](https://github.com/networknt/http-client/commit/56b9cb1676bfcf8b1514c67d159fb29530cd37e5)) (by Steve Hu)
- upgrade snakeyaml to 2.7 from 2.4 ([511a831](https://github.com/networknt/http-client/commit/511a8312b7e3ab9b95d9c913645efbc99d461ec6)) (by Steve Hu)
- upgrade to version 2.4.1-SNAPSHOT after release in master branch ([177433e](https://github.com/networknt/http-client/commit/177433e648fc3f5d3046192f1ab6df5ed2b6ba68)) (by Steve Hu)
- update changelog.md ([69a09e8](https://github.com/networknt/http-client/commit/69a09e84ab0e781a29677aa2e03df40e6cc44fb0)) (by Steve Hu)

## [2.4.0](https://github.com/networknt/http-client/tree/2.4.0) (2026-10-08)

**Commits:**

- fixes #55 upgrade to 2.4.0 and light-4j 2.4.0 ([6ea0364](https://github.com/networknt/http-client/commit/6ea03642c541bb131ecd7f8b2a3d1850485f2d16)) (by Steve Hu)
- upgrade encoder to 1.5.0 from 1.2.1 ([4b0daa2](https://github.com/networknt/http-client/commit/4b0daa299bf785bad6b6cce188325b2deadf6ea2)) (by Steve Hu)
- upgrade maven-javadoc to 3.12.0 ([3869f33](https://github.com/networknt/http-client/commit/3869f33b8eb762f60d46697fdea2332ab594d147)) (by Steve Hu)
- upgrade maven-version to 2.22.0 from 2.4 ([a3c7fe8](https://github.com/networknt/http-client/commit/a3c7fe810e5b3f8e6272fbe147832c623d29268b)) (by Steve Hu)
- upgrade mockito to 5.24.0 ([30362f1](https://github.com/networknt/http-client/commit/30362f13d3b40778d809eaef8d7468d5187a97c5)) (by Steve Hu)
- upgrade jackson to 2.22.3 from 2.22.1 ([4e80d11](https://github.com/networknt/http-client/commit/4e80d1194e618b4c4e4aec06bb6c096eea4a5ec9)) (by Steve Hu)
- upgrade maven-surefire to 3.6.0 ([c84d78e](https://github.com/networknt/http-client/commit/c84d78e7cae1227aa6cdd4b6d24f4660795a67f3)) (by Steve Hu)
- upgrade logback to 1.6.3 from 1.5.37 ([8f275e2](https://github.com/networknt/http-client/commit/8f275e2b093719ab821b24fd45b56b77d882d621)) (by Steve Hu)
- upgrade logback to 1.5.37 ([9991a46](https://github.com/networknt/http-client/commit/9991a469e42ec6ff4414f75b96c5b15fb3b40ab5)) (by Steve Hu)
- upgrade central-publishing-maven to 0.11.0 from 0.7.0 ([1f7005e](https://github.com/networknt/http-client/commit/1f7005e953169ef46454b491c2a4a63a47464be3)) (by Steve Hu)
- update jackson version to 2.22.1 ([d5d551e](https://github.com/networknt/http-client/commit/d5d551eaa128553fe3771fb3a29d667162630558)) (by Steve Hu)
- build: support Java 25 coverage ([ef7242c](https://github.com/networknt/http-client/commit/ef7242cce3aa3668534b7b9d89c7eeb444c6cb36)) (by Steve Hu)
- build: target Java 25 ([6b2cf83](https://github.com/networknt/http-client/commit/6b2cf834987e4aa0e9158a588a18d23860120f23)) (by Steve Hu)
- fixes #54 remove default cacerts password literal to avoid security scan flag ([683215f](https://github.com/networknt/http-client/commit/683215f809874da05543fb378a583e6604d90ea3)) (by Steve Hu)
- update gitignore ([fe2534b](https://github.com/networknt/http-client/commit/fe2534b06246f6f70ee5a24defa2c99a15256c5a)) (by Steve Hu)
- upgrade to 1.0.18 and update changelog ([31300af](https://github.com/networknt/http-client/commit/31300af5572724322484127045e7658b5b9835fd)) (by Steve Hu)

## [1.0.18](https://github.com/networknt/http-client/tree/1.0.18) (2026-04-27)

**Fixed bugs:**

- fixes #52 fix the client.verifyHostname false timing in Java 25
- fixes #50 log the error for jwk if response code is 400 and up (#51)
- fixes #49 remove unused org.apache package

## [1.0.17](https://github.com/networknt/http-client/tree/1.0.14) (2025-10-09)

**Fixed bugs:**

- upgrade to java 21
- fixes #46 refactor the config class for reload (#47)

## [1.0.16](https://github.com/networknt/http-client/tree/1.0.14) (2025-10-09)

**Fixed bugs:**

- Passing only the encoded jwt instead of the entire Jwt pojo to make it easier for reused by other classes leveraging oAuthHelper
- typo on info log
- removing the system time since "exp" is final expire date in Epoch millis
- adjust JWT renewal logic to use "exp" claim instead of response body "expire_in"
- fixes #45 DefaultTokenExchangeRequestComposer misses the csrf token
- upgrade maven gpg version

## [1.0.15](https://github.com/networknt/http-client/tree/1.0.14) (2025-07-17)

**Fixed bugs:**

- fixes #43 add token exchange request and update OauthHelper to support the grant type
- added unit test for JWT expiry (#42)
- fixes #40 add repositories and resolve javadoc issues

## [1.0.14](https://github.com/networknt/http-client/tree/1.0.14) (2025-05-26)

**Fixed bugs:**

- adjust JWT renewal logic to use "exp" claim instead of response body
- removing the system time since "exp" is final expire date in Epoch milliseconds
