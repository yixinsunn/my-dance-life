# Hiphop Battle 复盘 APP · QA / Reviewer 交付自检报告 v1.0

> 日期：2026-12-15
> 审查基线：`beca6a3`（工作区干净）
> 需求基准：`docs/需求梳理-v1.3-2026-12-14.md`
> 设计基准：`docs/方案设计-v1.4-2026-12-14.md`
> 目标设备：HUAWEI Mate 70 Pro+（PLA-AL10）/ HarmonyOS 4.3.0
> 审查方式：QA / Reviewer 系统性自检 + fresh 自动化、构建、静态检查、APK 审计与真机验证

## 最终结论

**Verdict: Ready for delivery（可以交付）**

基线 `beca6a3` 上所有已识别的 P0/P1 交付阻断项均已关闭；本轮独立执行 fresh JVM、全量真机 instrumentation、构建、Lint、APK 审计与真机 release 冷启动验证，未发现新的交付阻断问题。

> 说明：完整 instrumentation 使用与 release 同密钥签名的 debug 测试包原地运行（同一代码基线，不卸载现有应用）；运行结束后已原地恢复 fresh release APK，并验证安装包哈希一致。

---

# 1. Review

## 1. 主链路应有哪些测试，当前是否覆盖

| 主链路 | 实现与测试覆盖 | 状态 |
|---|---|---|
| SAF 选文件 → 缓存 → 格式探测 → 空间检查 → 复制 → 缩略图 → DB | `ImportUseCaseTest`、`ContentUriResolverTest`、`ImportChainIntegrationTest`、`RealVideoPipelineTest`、`RealBatchImportTest` | ✅ 覆盖 |
| 批量导入逐项进度、失败继续、重复确认、取消、缓存清理 | `BatchImportCoordinatorTest`、`BatchImportUseCaseTest`、`RealBatchImportTest`、`SystemBackNavigationTest` | ✅ 覆盖基础链路 |
| 视频库相簿视图优先、「全部视频」虚拟相簿、相簿内容列表 | `AlbumFirstLibraryTest`、`VideoLibraryScreenTest`、`AlbumUseCaseTest` | ✅ 覆盖 |
| 相簿嵌套、多对多归属、递归/非递归删除 | `AlbumUseCaseTest`、`AlbumTreeFlattenerTest`、`VideoLibraryScreenTest`、`MigrationTest` | ✅ 覆盖 |
| 详情页：大图、标签、相簿、全局笔记、时间轴笔记 | `VideoDetailScreenTest`、`DetailEditingPersistenceTest`、`DetailFrameGeneratorTest` | ✅ 覆盖 |
| 时间轴笔记：创建/编辑/删除、标记点、播放经过气泡、点击跳转 | `PlayerScreenTest`、`VideoDetailScreenTest`、`TimelineNoteNavigationActivityTest`、`TimelineNoteUseCaseTest` | ✅ 已补齐并覆盖 |
| 播放器：倍速、进度条、滑动、逐帧、整片循环、A-B、关键帧吸附、播放失败、比例适配 | `PlayerScreenTest`、`KeyframeResolverTest`、`RealVideoPipelineTest` | ✅ 覆盖；真实多规格素材仍属人工验证范围 |
| 视频库搜索：标签 AND/名称/全局笔记/时间轴笔记 + 命中跳转 | `VideoSearchUseCaseTest`、`VideoSearchScreenTest`、`PlayerScreenTest` | ✅ 覆盖 |
| 笔记页搜索：自由笔记 + 练习计划 + 点击跳转对应内容 | `NoteSearchUseCaseTest`、`NotesSearchScreenTest`、`PlanSearchNavigationActivityTest` | ✅ 覆盖 |
| 自由笔记与练习计划 CRUD、富文本、排序、状态 | `FreeNotesScreenTest`、`PlanScreenTest`、`FreeNoteUseCaseTest`、`PlanUseCaseTest` | ✅ 覆盖 |
| 删除视频级联、文件删除/隔离、孤儿扫描 | `CascadeDeleteTest`、`DeleteVideoUseCaseTest`、`OrphanScannerTest` | ✅ 覆盖 |
| 导出/恢复、损坏库恢复、v1→v4 迁移 | `MetadataExporterTest`、`MetadataRestorerTest`、`DatabaseRecoveryCoordinatorTest`、`DatabasePromoterTest`、`MigrationTest` | ✅ 覆盖 |

**仍缺少自动化覆盖的主链路：**

- 真实 Activity 级 SAF 文件选择 → 导入 → 播放完整链路（当前 SAF 解析与导入、Activity 导航分别测试）。
- 真实进程被杀/关机重启后的持久化验证（现有 `PersistenceReadTest`/`PersistenceWriteTest` 仅验证 Room 关闭重开）。
- 500MB/4K/HEVC/MOV/VFR/高帧率的真实播放、seek、逐帧与 A-B 精度验证。

## 2. 哪些异常路径还没覆盖

- 进程在导入缓存复制、DB 写入、缩略图生成、导出 `.tmp` 写入、损坏库恢复中途被系统杀死。
- 实际 I/O 触发 `ENOSPC`（当前空间策略已做前置预算与分块守卫，但真实磁盘满时机未注入）。
- 未知大小 SAF provider 在不同时间返回不一致大小、复制中途断开或写入异常。
- 两个导入批次并发提交、重复弹窗等待期间外部再次发起导入。
- 备份 JSON 含相簿环、重复 ID、非法外键、超大字段等恶意/损坏数据组合。
- 播放器后台切换、音频焦点丢失、Surface 重建、播放中途解码器失败。
- 标签大量并发创建同名、相簿大量数据导致管理弹窗溢出。
- 连接异常/文件权限被系统回收的 SAF URI 二次读取（目前主要覆盖无效 URI）。

## 3. 关键异常链路应有哪些测试，当前覆盖

| 异常链路 | 当前证据 | 缺口 |
|---|---|---|
| 不支持格式 / 元数据失败 | `ImportUseCaseTest`、`FormatProbeTest`、`MetadataExtractorTest` | 真实 HEVC/MOV 不支持组合未验证 |
| 空间不足（含 SAF 双副本） | `SpacePolicyTest`、`ContentUriResolverTest`、`ImportUseCaseTest` | 真实 I/O `ENOSPC` 未注入 |
| 重复导入确认/跳过/取消 | `ImportUseCaseTest`、`BatchImportCoordinatorTest`、`PendingImportDecisionTest` | 真实批量弹窗取消时序未做 Activity 级测试 |
| 删除记录失败 / 文件删除失败 / 隔离区 | `DeleteVideoUseCaseTest`、`CascadeDeleteTest`、`VideoLibraryScreenTest` | 隔离区重试路径未覆盖 |
| 损坏库无可恢复备份 / 恢复写入失败 / 提升失败 | `DatabaseRecoveryCoordinatorTest`、`DatabasePromoterTest`、`RestoreFailureFeedbackTest` | 恢复中途被杀未做崩溃注入 |
| 最新备份损坏回退旧备份 | `MetadataRestorerTest`、`RestoreFailureFeedbackTest` | 极大备份/OOM 未覆盖 |
| 正常库误暴露恢复入口 | `RestoreGateTest`、`DatabaseContentProbeTest`、`RestoreGateIntegrationTest` | 无 |
| 全局笔记重复/并发 | `GlobalNoteUseCaseTest`、`RestoreSanitizationTest` | 无 |
| 搜索特殊字符 | `VideoSearchUseCaseTest`、`NoteSearchUseCaseTest`、`LikeQueryTest` | 无 |
| 播放器无法播放/比例错误 | `PlayerScreenTest`、`DetailFrameGeneratorTest` | 播放中途异常未覆盖 |
| 系统返回导航 | `SystemBackNavigationTest` 9 项 | 无 |
| 迁移与旧数据保留 | `MigrationTest` 5 项（含 v3→v4 去重、相簿外键、数据保留） | 无 v1→v4 全链路升级、无真实旧 release 覆盖升级 |

## 4. 哪些权限边界没有卡住

**已卡住：**

- release APK 的 Manifest 没有 `INTERNET`、`ACCESS_NETWORK_STATE`、存储或通知权限声明。
- `aapt2 dump permissions` 仅显示内部 `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`。
- `allowBackup=false`、`fullBackupContent=false`、`dataExtractionRules` 已配置并验证。
- 仅 `MainActivity`（launcher）和受 `android.permission.DUMP` 保护的 `ProfileInstallReceiver` exported；release 中没有调试 FileProvider。
- 导入使用 SAF，不申请宽泛存储权限；恢复入口只在损坏库/空库状态显示，启动加载态不会误暴露。

**需记录的平台观察：**

- HarmonyOS `dumpsys package` 额外列出了 `POST_NOTIFICATIONS`（未授权）和 `com.huawei.permission.POPUP_BACKGROUND_WINDOW`（已授权），但 release APK Manifest 未声明这些权限；应用没有通知或后台弹窗代码。这是 HarmonyOS/targetSdk 35 的包管理器层行为，当前不构成应用主动越权，若要求严格权限最小化需平台侧确认。

## 5. 哪些输入缺乏校验

**已覆盖：**

- 标签、相簿、计划标题 1–100 字符；时间轴笔记 2,000 字符；富文本 10,000 字符。
- 导入格式白名单（MP4/MOV/M4V + H.264/HEVC/MPEG-4）。
- 备份 `storedName` 路径安全、schemaVersion 1..3、负时长/负大小/NaN/非法枚举消毒、重复全局笔记去重。
- 搜索 LIKE `% _ \` 转义。
- 相簿重命名/创建、标签去重、计划空白/超长输入均有 UI 与用例校验。

**仍有的 P2/P3 边界：**

- `TimelineNoteUseCase.create/update` 未在领域层拒绝 `positionMs < 0`（正常 UI 传入播放器非负位置，恢复时会归零）。
- SAF `displayName` / 视频 `originalName` 没有显式长度和控制字符上限。
- `InputValidation.isRichNoteValid` 允许空文本，`FreeNotesScreen` 可创建空白自由笔记。
- 搜索关键词没有最大长度限制。
- `TagUseCase.create/rename` 为先查后写，极端并发下依赖唯一索引抛异常。
- 损坏备份中若存在相簿环，`AlbumUseCase.deleteSubtree` 递归无 visited 保护；正常 UI 不会造环。

## 6. 哪些失败场景会让系统行为变差

1. 进程在导入/导出/恢复中途被杀，可能留下 `.tmp`、孤立文件或需要下一次启动孤儿扫描恢复；当前有启动扫描兜底，但无真实进程死亡注入证据。
2. SAF 真实磁盘满时可能在底层 `write` 抛 `IOException`，导入返回复制失败而非精确空间提示；前置预算和分块守卫已覆盖大部分场景，但 `ENOSPC` 竞态无法完全消除。
3. 标签并发创建或者相簿 parent 使用已删除 ID 时，UI 外层 `scope.launch` 未统一捕获 DB 异常；极端时序下可能中断该次 UI 任务。
4. 大量标签、相簿、时间轴笔记使用普通 `Column` 的弹窗没有滚动，可能溢出屏幕（P2）。
5. 真实 4K/HEVC/VFR 视频在旧设备或特殊编码上主要依赖 ExoPlayer 解码与 fallback，目前仅验证 sample MP4 和播放器错误 UI；解码性能/兼容性仍依赖真机素材验收。
6. 搜索结果未显示设计 v1.4 提到的“关键词摘要 + 高亮”，时间轴命中按逐条显示而非按视频聚合；不影响用户 v1.3 核心需求，但属于设计/展示差异（P2）。

## 7. 当前最值得跑的测试命令

```bash
export JAVA_HOME="$HOME/Library/Java/JDKs/jdk-17.0.21.1+2/Contents/Home"
export ANDROID_HOME="$HOME/Library/Android/sdk"

# 1. JVM 单元测试
./gradlew :app:testDebugUnitTest --rerun-tasks --console=plain

# 2. 编译 debug 与 release
./gradlew :app:assembleDebug :app:assembleRelease --console=plain

# 3. Lint（必须串行）
./gradlew :app:lintDebug :app:lintRelease --rerun-tasks --no-parallel --console=plain

# 4. 全量真机 instrumentation（需准备 debug 测试包；若真机已装 release，运行 Gradle connected 任务前需确认卸载/替换权限）
adb shell am instrument -w -r com.yixinsunn.mydancelife.test/androidx.test.runner.AndroidJUnitRunner

# 5. release 安装、冷启动与权限审计
adb install -r app/build/outputs/apk/release/app-release.apk
adb shell am start -W -n com.yixinsunn.mydancelife/.MainActivity
"$ANDROID_HOME/build-tools/35.0.0/apksigner" verify --verbose --print-certs app/build/outputs/apk/release/app-release.apk
"$ANDROID_HOME/build-tools/35.0.0/aapt2" dump permissions app/build/outputs/apk/release/app-release.apk
```

## 8. 哪些风险马上要修

**无 P0/P1 阻断风险。** 当前无需在交付前继续修改代码；以下仅作为后续增强项，不阻断本次交付：

- 补充真实 4K/HEVC/MOV/VFR 素材的播放/逐帧/A-B 真机验收记录。
- 补充进程强杀/重启、磁盘真实写满、恢复中断的故障注入。
- 对搜索摘要高亮、结果聚合展示与用户确认最终交互预期。
- 为大量标签/相簿/时间轴笔记弹窗增加滚动容器。
- 补齐 P2/P3 输入校验与相簿环防护。

## 9. 当前缺口按严重程度

| 级别 | 缺口 | 是否阻断交付 |
|---|---|---|
| **P0** | 无 | 否 |
| **P1** | 无 | 否 |
| **P2** | 搜索结果摘要/高亮未实现；时间轴命中聚合展示与设计假设不一致；大量弹窗无滚动；部分输入边界和并发/异常路径缺少测试；真实 4K/HEVC/MOV/VFR、重启/强杀和性能指标缺少 fresh 实测；无 Detekt/SpotBugs/SAST | 否 |
| **P3** | Lint 既有 3 个 warning（v26 目录冗余、未使用 `R.string.app_ready`、缺少 monochrome 图标）；方案设计文档状态仍写“待用户评审”；测试 APK 与测试数据残留未清理；HarmonyOS 自动附加权限记录待平台确认 | 否 |

## 10. 哪些地方还没有证据证明它是对的

- **本轮没有重新执行完整 16 条手工正反例清单**：用户此前已确认真机手工验收无问题，但本轮 QA/Reviewer 只独立执行了自动化、APK 审计、release 安装与冷启动。
- **真实关机/重启、系统强杀进程后的数据保留**：代码有 Room 重开/迁移/导出恢复测试，但没有本轮真实设备断电或崩溃注入证据。
- **500MB/4K/HEVC/MOV/VFR/高帧率播放与逐帧精度**：仅验证 `sample.mp4`、500MB 文件复制和关键帧解析，未做多规格真实素材端到端。
- **性能指标**：100 条列表渲染 `<500ms` 有测试、500MB 复制有测试；搜索 `<100ms`、seek `<300ms`、导出 `<1s`、详情大图首抽 `≤1s` 无本轮设备测量数据。
- **完整自动化验证运行在 debug 测试变体**：使用同一 release 证书重签并原地运行全量 210 项测试；最终 release APK 单独安装、哈希核对和冷启动验证通过，但未直接在 release 变体上运行完整 instrumentation。

---

# 2. Evidence

## 2.1 代码证据

### 单元测试、集成测试

- **JVM 单元测试**：`147/147` 通过，0 failures / 0 errors / 0 skipped。
- **fresh 真机 instrumentation**：`adb shell am instrument -w -r ...` 返回 **`OK (210 tests)`**，`Time: 72.185`，0 failed / 0 skipped。
- **同代码基线的前序回归**：连续两轮 Gradle 全量 instrumentation 均 `210/210` 通过；本轮再次 fresh 执行 `am instrument` 同样通过。
- 本轮修复均遵循 TDD：先红后绿，未删除、跳过或降低测试标准。

### 编译、Lint、静态扫描、数据库、Schema

- `:app:assembleDebug :app:assembleRelease`：成功。
- `lintDebug`：0 errors / 2 warnings（`mipmap-anydpi-v26` 冗余、`R.string.app_ready` 未使用）。
- `lintRelease`：0 errors / 3 warnings（上述两项 + 缺少 monochrome 图标）。
- **静态扫描边界**：仅配置 Android Lint；未配置 Detekt、SpotBugs 或独立 SAST。
- **Room Schema v4**：9 张表；`tags.name` 唯一、`global_notes.videoId` 唯一、视频/标签/相簿/时间轴/全局笔记外键级联、`albums.parentId` 自引用 `SET NULL`、必要索引存在；`MigrationTest` 5 项通过。
- **本地备份 Schema**：`MetadataSnapshot` schemaVersion 3，恢复端接受 1..3，拒绝未来版本与不安全 `storedName`；无外部 API。

## 2.2 功能证据

- **视频导入/管理**：格式、空间双副本预算、重复提示、批量失败续行、缓存清理、原文件复制到私有空间均已实现并测试；真实 500MB 复制测试通过。
- **视频库/相簿/详情**：相簿视图优先、虚拟「全部视频」、嵌套相簿、多相簿归属、详情编辑链路均有自动化测试。
- **时间轴笔记**：创建/编辑/删除、进度条标记、播放气泡、详情页点击跳转、播放器笔记列表跳转、搜索命中跳转均覆盖。
- **播放器**：六档倍速、进度条逐帧吸附、左右滑动、逐帧步进、整片循环、A-B 循环、A 点关键帧吸附、比例适配、解码失败提示均覆盖；无转码路径。
- **双搜索**：视频搜索（标签 AND/名称/全局笔记/时间轴笔记）和笔记搜索（自由笔记/计划）数据层与命中跳转均覆盖；设计要求中的摘要高亮/时间轴聚合展示仍未实现（P2）。
- **自由笔记/练习计划**：富文本样式、CRUD、计划优先级/三态状态/拖拽排序/搜索跳转对应计划均覆盖。
- **删除、持久化、备份恢复**：级联删除、文件隔离、孤儿扫描、JSON 7 份滚动、损坏库临时库恢复与原子提升均覆盖。

## 2.3 非功能性证据

1. **数据一致性**：视频删除级联、全局笔记事务替换、恢复全量事务、v4 schema 唯一/外键约束、损坏库临时库恢复均有测试；相簿环、恶意备份等 P2/P3 边界仍可加固。
2. **安全保障**：release APK 无网络权限、无宽泛存储权限、`allowBackup=false`、`fullBackupContent=false`、`dataExtractionRules` 配置、仅受 `DUMP` 保护的组件 exported；未发现应用主动越权。HarmonyOS 包管理器额外显示的系统权限需平台侧确认。
3. **性能**：100 项列表渲染 `<500ms` 测试通过、500MB 文件复制通过、关键帧解析在 IO 线程；搜索/seek/导出/详情大图指标缺乏本轮设备测量。
4. **并发**：导入 `Mutex` 串行化、全局笔记并发事务、导出互斥、搜索取消旧请求均有测试；缺少真实批量/导出/删除并发压力及标签并发唯一性测试。
5. **兼容性**：目标真机 PLA-AL10 / HarmonyOS 4.3，`minSdk 26`、`targetSdk 35`，release APK v2 签名有效；真实多规格媒体兼容性仍未完整验证。
6. **可用性**：中文界面、主要异常反馈、系统返回处理、时间轴跳转、计划搜索跳转均完成；大量条目弹窗滚动与空笔记等 P2 交互仍可改进。
7. **数据迁移**：v1→v2、v2→v3、v3→v4 迁移与数据保留测试通过；未覆盖 v1→v4 全链路迁移和真实旧版本侧载升级。

## 2.4 业务证据

1. **正常案例**：JVM 147/147、真机 instrumentation 210/210，覆盖真实 sample MP4 导入/探测/缩略图/DB、相簿详情、播放器交互、双搜索、自由笔记、练习计划、系统返回。
2. **边界案例**：名称 100 字符、时间轴 2,000 字、富文本 10,000 字、搜索特殊字符、100 条列表、500MB 复制、SAF 双副本空间、重复导入确认。
3. **异常案例**：不支持格式、空间不足、元数据失败、DB 记录失败、删除文件失败隔离、损坏库恢复失败/提升失败、最新备份损坏回退、播放器启动失败、搜索通配符。
4. **核心业务要求**：时间轴笔记直接跳转、计划搜索跳转、系统返回、SAF 空间预算、关键帧吸附、恢复门禁均已修复；未发现 P0/P1 业务违背。手工 16 条正反例本轮未重复执行，属于用户历史手工验收证据。

---

# 3. Final Decision

**Ready for delivery（可以交付）。**

- 工作区干净，基线提交 `beca6a3`。
- JVM `147/147`、fresh 真机 instrumentation `OK (210 tests)`、debug/release 构建成功、Lint 0 errors。
- fresh release APK：8.6 MB，SHA-256 `3d627373f4d0944cb8a7a0d37ed0b2625b870dbe380e7c75889d6ec58ad3aa22`，v2 签名有效，无网络权限；已安装至真机，安装包哈希与 fresh 构建一致。
- 真机冷启动：`Status: ok`，`LaunchState: COLD`，`TotalTime: 244ms`，进程存活，`MainActivity` 为当前焦点，logcat 无 `FATAL EXCEPTION`。

当前没有 P0/P1 交付阻断项；剩余 P2/P3 属于后续增强、真实多规格素材验收或平台确认，不影响本次交付结论。
