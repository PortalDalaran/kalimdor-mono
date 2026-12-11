# 后端工具类索引

| 项 | 值 |
|---|---|
| 范围 | `kalimdor-framework` 的 `*Utils` / `*Helper`，`kalimdor-starters` 的 `*Utils` / `*Util` / `*Coder` / `*Helper`，业务模块里的 `*Utils`。不含测试 |
| 包根 | `io.github.portaldalaran.kalimdor` |
| 日期 | 2026-12-11 |

签名以类源码为准。本页只记场景、类、public 方法名。新增或重命名 public 方法时，在对应类补一行方法名。

`kalimdor-launcher`，以及 starter 里的 `mcp`、`mq`、`redis`、`sms`、`web`，没有这类工具类。

## 0. 怎么用

写 Java 辅助逻辑前先看 §1。命中就调用表里的类，再打开该类看当前签名。§2–§4 是方法名，用来确认「这个类有没有这个能力」。

同名属性拷贝用 `BeanUtils`。分页结果用 `PageResultUtils`。字段映射复杂时用 MapStruct。业务 JSON 用 `commons.json.JsonUtils`；要带 `BaseEnum` 序列化时用 `core.utils.JacksonUtils`。

加密走配置里的密钥时用 `CryptHelper`。调用方自己持有密钥时用 §3 的 `*Coder`。忽略租户用 `TenantUtils`，忽略数据权限用 `DataPermissionUtils`。

## 1. 场景入口

| 场景 | 类 |
|---|---|
| JSON 序列化 / 解析 | `commons.json.JsonUtils` |
| 带 `BaseEnum` 的 JSON | `core.utils.JacksonUtils` |
| `java.util.Date` | `commons.date.DateUtils` |
| `LocalDateTime` | `commons.date.LocalDateTimeUtils` |
| 对象 / 列表同名拷贝 | `commons.utils.BeanUtils` |
| `PageResult` 转 VO | `core.utils.PageResultUtils` |
| 抛业务异常 | `core.utils.ServiceExceptionUtils` |
| 读异常根因 | `commons.exception.ExceptionUtils` |
| 金额（元，两位，四舍五入） | `commons.number.MoneyUtils` |
| 数字解析、中文大写、比率 | `commons.number.NumberUtils` |
| 精度舍入 | `commons.number.PrecisionUtils` |
| 集合转换、过滤、去重 | `commons.collection.CollectionUtils` |
| Map | `commons.collection.MapUtils` |
| 数组 | `commons.collection.ArrayUtils` |
| Bean Validation | `commons.utils.ValidationUtils` |
| 邮箱、IP、URL、手机号格式 | `commons.utils.RegexUtils`（手机号也可 `ValidationUtils.isMobile`） |
| `{key}` 命名占位（参数是 Map） | `commons.text.StringFormatUtils` |
| 截断、前后缀、下划线 | `commons.text.CharSequenceUtils` |
| Excel 读写 | `fio.excel.utils.ExcelUtils` |
| Excel 字典列填充 | `fio.excel.utils.DictConvertUtils` |
| 当前请求 / 响应 | `commons.http.ServletUtils`、`RequestUtils`、`HttpContextUtils` |
| 对外 HTTP 调用 | `commons.http.HttpClient5Utils` |
| 本地文件 | `commons.file.FileUtils`、`FileTypeUtils` |
| 业务文件上传下载 | `infra.api.file.FileApi`（不在本页工具类里） |
| 链路 traceId | `commons.monitor.TracerUtils` |
| 键值对转 Map | `core.utils.KeyValueUtils` |
| 从容器取 Bean、判断 profile | `core.helper.SpringBeanHelper`（`commons.spring.SpringBeanUtils` 也有 `getBean`、`registerBean`） |
| Spring EL | `commons.spring.SpringExpressionUtils`（`core.helper.SpringExpressionHelper` 方法名相同） |
| 解开 AOP 代理 | `commons.spring.SpringAopUtils` |
| 字典 label / value | `core.helper.DictHelper` |
| 组装统一响应 | `core.helper.ResultHelper` |
| 当前语言 | `core.helper.LanguageHelper` |
| 客户端 IP | `commons.http.IPInfoHelper` |
| 图片另存为 jpg | `commons.image.ImageHelper` |
| 按配置密钥加解密 | `crypt.CryptHelper` |
| 自带密钥的 AES / DES / RSA / 国密 | `crypt` 下 `*Coder`、`SM3Utils`、`HMacUtils`、`MD5Utils`、`SHACoder`，见 §3 |
| 指定租户执行、忽略租户 | `tenant.core.util.TenantUtils` |
| 忽略数据权限 | `dp.util.DataPermissionUtils` |
| 从请求取 Token、写入登录用户 | `security.core.util.SecurityFrameworkUtils` |
| WebSocket 会话里的登录用户 | `websocket.core.util.WebSocketFrameworkUtils` |
| Cron 是否合法、下次执行时间 | `job.core.util.CronUtils` |
| MyBatis 分页、表名、列名 | `orm.mybatis.utils.MyBatisUtils` |
| 判断数据库类型 | `orm.mybatis.utils.JdbcUtils` |
| OAuth2 回调地址、scope | `auth.utils.oauth2.OAuth2Utils` |
| 缩略图 path | `infra.service.file.ThumbPathUtils` |

## 2. 类与方法名

### 2.1 kalimdor-commons

| 类 | 方法名 |
|---|---|
| `cache.CacheUtils` | `buildAsyncReloadingCache`、`buildCache` |
| `clazz.ClassLoaderUtils` | `getContextClassLoader`、`getSystemClassLoader`、`getClassLoader`、`loadClass`、`loadPrimitiveClass`、`isPresent` |
| `clazz.ClassUtils` | `getEntity`、`getTypeArgument`、`getTypeArguments`、`toParameterizedType`、`getGenerics`、`getClasses`、`getClassGenricType`、`getUserClass`、`newInstance`、`isAllAssignableFrom`、`isBasicType`、`isPrimitiveWrapper` |
| `clazz.ReflectionUtils` | `getDeclaredFields`、`invokeGetter`、`invokeSetter`、`getFieldValue`、`setFieldValue`、`invokeMethod`、`invokeMethodByName`、`getAccessibleField`、`getAccessibleMethod`、`getAccessibleMethodByName`、`makeAccessible` |
| `clazz.ResourceUtils` | `getResource` |
| `collection.ArrayUtils` | `isEmpty`、`isAllEmpty`、`isAllNotEmpty`、`hasEmpty`、`isNotEmpty`、`equalsAny`、`defaultIfNull`、`isArray`、`get`、`clone` |
| `collection.CollectionUtils` | `containsAny`、`isAnyEmpty`、`anyMatch`、`filterList`、`distinct`、`convertList`、`convertListByFlatMap`、`mergeValuesFromMap`、`convertSet`、`convertSetByFlatMap`、`convertMap`、`convertMapByFilter`、`convertMultiMap`、`convertMultiMap2`、`convertImmutableMap`、`isEmpty`、`isNotEmpty`、`diffList`、`getFirst`、`findFirst`、`getMaxValue`、`getMinValue`、`getMinObject`、`getSumValue`、`addIfNotNull`、`addAll`、`singleton`、`newArrayList`、`intersectionDistinct`、`emptyIfNull`、`subtract` |
| `collection.MapUtils` | `getList`、`isEmpty`、`findAndThen`、`newHashMap`、`getStr` |
| `date.DateUtils` | `of`、`addTime`、`addDate`、`isExpired`、`isToday`、`diff`、`buildTime`、`max`、`parseDateToString`、`getFormatter`、`getDefaultFormatter` |
| `date.LocalDateTimeUtils` | `addTime`、`beforeNow`、`afterNow`、`buildTime`、`buildBetweenTime`、`isBetween`、`checkTimeOverlap`、`fromTimestamp` |
| `exception.ExceptionUtils` | `getMessage`、`getSimpleMessage`、`getThrowableList`、`getRootCause`、`getRootCauseMessage` |
| `file.FileTypeUtils` | `getMineType`、`getExtension`、`writeAttachment`、`isImage` |
| `file.FileUtils` | `copyFile`、`copyDirectiory`、`generateCurrentTimeFileName`、`renameFile`、`bytesToHexString`、`getTypeByStream`、`writeFile`、`writeBytes`、`readFileByLines`、`readFileLines`、`readBytes`、`endWithMatches`、`delete`、`createTempFile`、`generatePath`、`mainName`、`extName`、`touch`、`mkParentDirs`、`mkdir`、`mkdirsSafely`、`getParent`、`file`、`getAbsolutePath`、`isAbsolutePath`、`normalize`、`getUserHomePath` |
| `ftp.FtpUtils` | `newClient`、`upload`、`download`、`delete`、`listNames`、`exists`、`mkdir`、`mkdirs` |
| `ftp.SftpUtils` | `newClient`、`newClientWithPrivateKey`、`upload`、`download`、`delete`、`listNames`、`exists`、`mkdir` |
| `http.HttpClient5Utils` | `httpGetRequest`、`httpPostRequest`、`httpGetAsyncRequest` |
| `http.HttpContextUtils` | `getHttpServletRequest`、`getHttpServletResponse`、`isAjax`、`isHttps`、`isHttp`、`readRaw`、`encodeUtf8`、`removeUrlQuery`、`append`、`obtainBasicAuthorization`、`decodeParamMap` |
| `http.RequestUtils` | `getRequest`、`getContextPath`、`getServerUrl`、`getServerAndContextUrl`、`getScheme`、`getPort`、`getHost`、`getIp`、`getBody`、`getParamMap` |
| `http.ServletUtils` | `writeJSON`、`isJsonRequest`、`getRequest`、`getUserAgent`、`writeAttachment` |
| `image.ImageUtils` | `isValidImageExt`、`isImage`、`markPosition` |
| `json.JsonUtils` | `init`、`toJsonString`、`toJsonByte`、`toJsonPrettyString`、`parseObject`、`parseObjectQuietly`、`parseArray`、`parseTree`、`isJson`、`isJsonObject` |
| `monitor.TracerUtils` | `getTraceId` |
| `number.MoneyUtils` | `normalizeYuan` |
| `number.NumberUtils` | `parseLong`、`parseInt`、`int2chineseNum`、`bigDecimal2chineseNum`、`calcRate`、`isNumber`、`isInteger`、`isLong`、`isDouble` |
| `number.PrecisionUtils` | `convert`、`toFloat`、`toDouble`、`toBigDecimal`、`ceiling`、`floor`、`round` |
| `object.ObjectUtils` | `max`、`isEmpty` |
| `spring.SpringAopUtils` | `getTarget` |
| `spring.SpringBeanUtils` | `getBean`、`registerBean`（`setApplicationContext`、`setContext` 是容器回调） |
| `spring.SpringExpressionUtils` | `parseExpression`、`parseExpressions` |
| `text.AsciiUtils` | `native2Ascii`、`ascii2Native`、`stringToAscii`、`asciiToString` |
| `text.CharSequenceUtils` | `maxLength`、`lowerFirst`、`upperFirst`、`removePrefix`、`removeSuffix`、`removePrefixIgnoreCase`、`emptyToDefault`、`addPrefixIfNot`、`startWith`、`subBefore`、`subAfter`、`subBetween`、`toUnderline`、`isNumber`、`isFileSeparator`、`trimStart`、`trimEnd`、`trim`、`isBlankChar` |
| `text.StringFormatUtils` | `format`、`findAll` |
| `text.chinese.PingYinUtils` | `stringToPinyin`、`charToPinyin`、`hanziToPinyin`、`stringArrayToString`、`charArrayToString`、`getHeadByChar`、`getHeadByString` |
| `text.chinese.StrokeCountUtils` | `getStrokeCount` |
| `utils.BeanUtils` | `toBean`、`copyProperties` |
| `utils.RegexUtils` | `is`、`isNumber`、`isEmail`、`isIP`、`isMobile`、`isUrl`（另有 `MOBILE`、`EMAIL` 等正则常量） |
| `utils.SystemUtils` | `getPid`、`getHostName`、`getHostAddress`、`getOsName`、`getOsVersion`、`getOsArch`、`getJavaVersion`、`getJavaVendor`、`isWindows`、`isLinux`、`isMac` |
| `utils.UUIDUtils` | `get` |
| `utils.ValidationUtils` | `isMobile`、`validate` |
| `utils.ZipUtils` | `zip`、`unzip`、`getFiles`、`getFilePathName`、`compressFilesZip`、`getZipOutputStream` |

### 2.2 kalimdor-core

| 类 | 方法名 |
|---|---|
| `core.utils.JacksonUtils` | `toJson`、`parse` |
| `core.utils.KeyValueUtils` | `convertMap` |
| `core.utils.PageResultUtils` | `toBean` |
| `core.utils.ServiceExceptionUtils` | `exception`、`exception0`、`invalidParamException`、`doFormat` |

### 2.3 kalimdor-fio

| 类 | 方法名 |
|---|---|
| `fio.excel.utils.DictConvertUtils` | `fill` |
| `fio.excel.utils.ExcelUtils` | `write`、`read`、`readAllSync`、`getFileName`、`successResult`、`indexToColName` |

### 2.4 Helper（类名不是 Utils）

| 类 | 方法名 |
|---|---|
| `commons.http.IPInfoHelper` | `getIpAddr`、`getIPInfoByTaoBaoAPI` |
| `commons.image.ImageHelper` | `saveImageAsJpg` |
| `core.helper.DictHelper` | `load`、`init`、`clearCache`、`parseDictDataLabel`、`getDictDataLabelList`、`parseDictDataValue`、`getDictDataValueList` |
| `core.helper.LanguageHelper` | `language`、`locale` |
| `core.helper.ResultHelper` | `buildSuccessResult`、`buildExceptionMessage` |
| `core.helper.SpringBeanHelper` | `getBean`、`getBeansOfType`、`getBeansWithAnnotation`、`containsBean`、`isSingleton`、`getType`、`registerBean`、`getApplicationContext`、`getActiveProfiles`、`getActiveProfile`、`isProd`（`setApplicationContext`、`setContext` 是容器回调） |
| `core.helper.SpringExpressionHelper` | `parseExpression`、`parseExpressions` |

## 3. kalimdor-starters

业务加密优先 `CryptHelper`，它读 `CryptProperties` 里的密钥。下面的 `*Coder` 要调用方自己传入密钥或算法参数。

| 类 | 方法名 |
|---|---|
| `crypt.CryptHelper` | `encryptByRSA`、`decryptByRSA`、`encryptByDES`、`decryptByDES`、`encryptByAES`、`decryptByAES`、`encryptBySM2`、`decryptBySM2`、`signBySM2`、`verifySignBySM2`、`encryptBySM4`、`decryptBySM4`、`getSHA` |
| `crypt.sm.SM2Coder` | `encrypt`、`decrypt`、`sign`、`verifySign` |
| `crypt.sm.SM3Utils` | `digest`、`sm3` |
| `crypt.sm.SM4Coder` | `encrypt`、`decrypt`、`resolveSm4Iv`、`generateKey`、`generateIv` |
| `crypt.utils.AESCoder` | `encrypt`、`decrypt` |
| `crypt.utils.DESCoder` | `encrypt`、`decrypt` |
| `crypt.utils.RSACoder` | `encryptByPublicKey`、`decryptByPublicKey`、`decryptByPrivateKey`、`getPrivateKey`、`getPrivateKeyByPath`、`getPublicKey`、`generateKey`、`sign`、`verify`、`byte2hex`、`hex2byte` |
| `crypt.utils.SHACoder` | `getSHA`、`getSha224`、`getSha256`、`getSha384`、`getSha512` |
| `crypt.utils.HMacUtils` | `sign`、`signBase64` |
| `crypt.utils.MD5Utils` | `MD5`、`MD5Lower`、`MD5Upper`、`getFileMD5`、`checkFileMD5` |
| `crypt.utils.Hex2Util` | `parseByte2HexStr`、`parseHexStr2Byte` |
| `dp.util.DataPermissionUtils` | `executeIgnore`、`addDisableDataPermission`、`removeDataPermission` |
| `job.core.util.CronUtils` | `isValid`、`getNextTimes` |
| `orm.mybatis.utils.MyBatisUtils` | `buildPage`、`buildPageByTaming`、`addInterceptor`、`getTableName`、`buildColumn`、`findInSet` |
| `orm.mybatis.utils.JdbcUtils` | `isConnectionOK`、`getDbType`、`isSQLServer` |
| `security.core.util.SecurityFrameworkUtils` | `obtainAuthorization`、`setLoginUser` |
| `tenant.core.util.TenantUtils` | `execute`、`executeIgnore`、`addTenantHeader` |
| `websocket.core.util.WebSocketFrameworkUtils` | `setLoginUser`、`getLoginUser`、`getLoginUserId`、`getLoginUserType`、`getTenantId` |

## 4. 业务模块

这两个类只服务本模块，别的模块要同样能力时先看这里，再决定要不要依赖。

| 类 | 方法名 |
|---|---|
| `auth.utils.oauth2.OAuth2Utils` | `buildAuthorizationCodeRedirectUri`、`buildImplicitRedirectUri`、`buildUnsuccessfulRedirect`、`getExpiresIn`、`buildScopeStr`、`buildScopes` |
| `infra.service.file.ThumbPathUtils` | `derive`、`toMainBody`、`isImagePath`、`isThumb` |
