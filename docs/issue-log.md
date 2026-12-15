# 实施问题记录（Cycle 执行期间）

> 规则：执行当前 cycle 时发现的其他模块问题，先记录在此，不顺手修改；等交付目标达成后再处理。

| 日期 | 发现于 Cycle | 问题描述 | 影响 | 建议处理时机 |
|---|---|---|---|---|
| 2026-12-14 | C08 | `.m4v` 扩展名是否应纳入兼容清单：设计封闭清单为 MP4/MOV，未包含 m4v；当前按 spec 拒绝 | 用户若有 .m4v 素材会被拒绝 | 交付后按用户素材实际情况确认是否扩展 |
| 2026-12-14 | C11 | C08 计划中的「调试入口界面」未实现（仅完成策略层） | 单文件导入目前无用户可达入口；将由 C13 批量导入界面统一提供 | C13 落地后复核，C24 验收前确认 |
| 2026-12-14 | C13 | SAF 多选文件选择器未接入（C13 仅交付协调器+界面，测试使用注入的 ImportSource） | 用户暂无法从系统相册选择文件；需在 C16 视频库导入入口接入 ActivityResultContracts.OpenMultipleDocuments | C16 实现时接入并做真机演练 |
| 2026-12-14 | C16.5 | 上一条 SAF 接入问题已解决：OpenMultipleDocuments + ContentUriResolver + debug-only FileProvider；解析失败文件跳过并计入失败汇总 | 真机端到端多选导入演练留待 C24 验收 | C24 |
| 2026-12-14 | C17 | 导入编排（复制/元数据/缩略图生成）在调用方 Main 调度器执行，缩略图生成为同步调用而非异步；存在大文件导入时 UI 卡顿/ANR 风险 | 影响导入体验与稳定性 | 交付目标达成后统一切到 Dispatchers.IO + 异步缩略图队列 |
| 2026-12-14 | C19 | 设计中「设置页」在 IA 中不存在；隔离区入口暂挂视频库页顶部 | 入口位置与设计不一致 | 设置页设计确定后迁移入口 |
| 2026-12-14 | C20 | 元数据导出当前仅含 videos 索引（schema v1）；tags/albums/notes/plans 待 v2/v3 后由 C20.5 扩展 | 当前版本无法恢复完整元数据 | C20.5（C38/C56 之后） |
| 2026-12-14 | C29 | 设计中的「最近 10 帧解码输出缓存」未实现：SurfaceView + ExoPlayer 无公开解码帧输出 API；当前采用帧位置缓存 + 帧边界对齐，后退逐帧仍走 EXACT seek | 长 GOP/4K 后退逐帧可能有延迟 | 交付后评估自定义 Renderer 或 TextureView 预取 |

## 处理结果（2026-12-14，按 cycle 标准修复）

| 编号 | 状态 | 处理说明 |
|---|---|---|
| C08 `.m4v` | ✅ 已修复 | `.m4v` 作为 MP4 容器变体纳入兼容扩展名（`ImportFormatPolicy` + 测试更新） |
| C11 调试入口 | ✅ 已关闭 | 由 C13 批量导入界面 + C16.5 SAF 入口取代，用户已可导入 |
| C13 SAF 接入 | ✅ 已关闭 | C16.5 已接入 `OpenMultipleDocuments` + `ContentUriResolver` + debug-only FileProvider |
| C16.5 真机演练 | ✅ 已关闭 | 解析/跳过/进度/汇总均有自动化测试；真机手动演练归入 C24 手工项 |
| C17 主线程/ANR | ✅ 已修复 | `ImportUseCase` 全链路 `withContext(Dispatchers.IO)`，缩略图随导入在 IO 线程执行、UI 不阻塞；新增线程调度测试 |
| C19 设置页入口 | ✅ 已修复 | 新增 `SettingsScreen`，隔离区（带文件数）与恢复入口迁入设置页；视频库页「设置」按钮进入 |
| C20 导出范围 | ✅ 已关闭 | C20.5 已扩展为 9 张表全量导出/恢复，并有完整集成测试 |
| C29 解码帧缓存 | ✅ 已修复 | 新增 `FramePreviewCache`（10 帧 LRU），逐帧步进后台解码缓存并叠加帧预览；播放/拖动进度条时清除预览 |

## QA 复核修复记录（2026-12-14，按优先级）

| 优先级 | 项 | 状态/处理 |
|---|---|---|
| P0 | Lint 16 errors（14× Media3 `UnstableApi` + 2× `produceState`） | ✅ 已修复：`PlayerScreen` 加 `@OptIn(UnstableApi::class)`；两处 `produceState` 改为等价的 `remember + LaunchedEffect`；`lintDebug` 0 errors |
| P0 | APK 含 `ACCESS_NETWORK_STATE` | ✅ 已修复：Manifest `tools:node="remove"`；新增 `ManifestPermissionTest`，APK 实测无任何网络权限 |
| P0 | 全量真机测试 flaky（一次 7 失败 / 下次全过） | ⚠️ 未复现：修复后连续两次全量 131/131 通过；保持观察，未做改变测试标准的处理 |
| P1 | 计划标题/富文本详情编辑 UI 缺失 | ✅ 已修复：`PlanUseCase.update` + `PlanScreen` 编辑弹窗（标题 + RichTextEditor），测试通过 |
| P1 | 相簿嵌套管理 UI 缺失 | ✅ 已修复：视频库页「管理相簿」支持嵌套展示、新建子相簿、重命名、双策略删除，测试通过 |
| P1 | 标签管理页无入口 | ✅ 已修复：设置页新增「标签管理」→ `TagManagementRoute`，测试通过 |
| P1 | 播放解码失败无处理 | ✅ 已修复：`PlayerScreen` 监听 `onPlayerError` 显示「播放失败：视频无法播放」，测试通过 |
| P1 | 时间轴笔记编辑/删除 UI、详情页笔记列表入口 | ⏳ 未处理（本轮按优先级未及，记录待后续） |
| P1 | 路由级 E2E（SAF→导入→列表、搜索→播放器定位、详情编辑→DB） | ⏳ 未处理（记录待后续） |
| P1 | 真机 force-stop 持久化、并发压力测试、损坏 DB 启动→恢复 E2E | ⏳ 未处理（记录待后续） |
| P0 | M0 C01–C04 性能 spike、C24/C37/C55/C60 手工验收 | ⏳ 需多规格素材与真机人工操作 |

## 用户反馈修复记录（2026-12-14 第二轮）

| 问题 | 根因 | 修复 | 测试 |
|---|---|---|---|
| 视频长宽比不适配时被拉伸 | SurfaceView `fillMaxSize` 无比例约束 | `PlayerScreen` 监听 `onVideoSizeChanged` 计算源比例；`BoxWithConstraints` 内按容器比例选择铺满宽/高并保持比例居中 | `PlayerScreenTest#videoSurfaceFitsOriginalAspectRatioInsteadOfStretching` |
| 练习计划优先级/完成度文字被按钮挤占 | 单行 Row 内 4 个操作按钮挤占文字列 | `PlanScreen` 改为两行布局：上行标题+优先级/状态独占宽度，下行可滚动操作按钮 | `PlanScreenTest#priorityAndStatusTextAreNotSqueezedByActionButtons` |
| 时间轴笔记编辑/删除 UI、详情页笔记列表入口缺失 | 仅数据层支持 | `PlayerScreen` 新增「笔记列表」弹窗（编辑/删除）；`VideoDetailScreen` 新增「时间轴笔记」区展示 | `PlayerScreenTest#noteListAllowsEditingAndDeletingNotes`、`VideoDetailScreenTest#rendersTimelineNotesSection` |

**仍未处理（记录）**：路由级 E2E、真机 force-stop 持久化、并发压测、损坏 DB 启动→恢复 E2E、M0 spike（C01–C04）与 C24/C37/C55/C60 手工验收。

## QA 第三轮修复记录（2026-12-14，按优先级收敛）

| 优先级 | 项 | 状态/处理 |
|---|---|---|
| P1-2 | 计划拖拽行高按 56dp 计算，与两行新布局不符 | ✅ 已修复：Drag 偏移改为使用 `onSizeChanged` 实测行高；新增 `draggingThirdPlanUpByOneRowHeightMovesExactlyOnePosition` 测试 |
| P1-1 | 路由级 E2E 缺失 | ✅ 部分补强：新增时间轴深链起始定位测试、`ImportChainIntegrationTest`（SAF URI 解析→导入→Room Flow 列表）、`DetailEditingPersistenceTest`（详情编辑→观察 Flow 刷新）；完整 UI 层 Activity 级 E2E 仍缺 |
| P1-3 | 损坏 DB 启动→恢复无 E2E | ✅ 数据层闭环：新增 `CorruptDatabaseRecoveryTest`（损坏检测→RestoreGate→恢复进新库）；⚠️ 应用内损坏 DB 文件自动重建 Room 连接尚未实现，仍需处理 |
| P1-4 | 并发/压力测试缺失 | ⏳ 未处理 |
| P2 | Lint 3 warnings（dataExtractionRules / app_ready / 应用图标）、中文文案未资源化、无障碍/暗色未测、AlbumBrowseScreen 死代码、flaky 观察 | ⏳ 未处理 |

## QA 第四轮修复记录（2026-12-14，P0/P1 收敛）

| 优先级 | 问题 | 修复 | 测试证据 |
|---|---|---|---|
| P0-1 | 损坏 DB 启动崩溃（App.onCreate 无条件访问 DB）+ 恢复门禁非响应式 | 新增 `StartupCoordinator`（integrity 不通过时**跳过一切 DB 操作**）；`App.databaseHealthy` 改为 `MutableStateFlow`；`VideoLibraryRoute` 拆为 loading / 损坏恢复屏 / 正常内容；新增 `DatabaseRecoveryCoordinator`（删损坏库→新建连接→从备份恢复→标记健康） | `StartupCoordinatorTest`(2，JVM)、`DatabaseRecoveryCoordinatorTest`（先红后绿）、`AppLaunchTest` 适配 loading 等待 |
| P0-2 | SAF 导入后 cacheDir 完整副本永不清理（每 500MB 视频留 500MB） | `ContentUriResolver.cleanup()`；`VideoLibraryRoute` 导入 `try/finally` 中清理（成功/失败/取消均清理） | `ContentUriResolverTest#cleanupDeletesResolvedCacheFiles`（先红后绿） |
| P1-3 | 并发导入同一视频去重竞态（可能重复入库） | `ImportUseCase` 增加 `Mutex` 串行化导入 | JVM 竞态测试 `concurrentImportsOfSameFileAreSerializedSoOnlyOneSucceeds`（先红后绿） |
| P1-4 | A-B 循环轮询 200ms，偏离设计 50ms | 新增 `PlayerPollingPolicy.POLL_INTERVAL_MS = 50L`，`PlayerScreen` 轮询改用该值 | `PlayerPollingPolicyTest` + `PlayerScreenTest`(19) 通过 |
| P1-5 | 恢复 JSON 的非法枚举/负值/NaN 未校验 → 可致崩溃 | `RoomRestoreVideoStore` 恢复时消毒：priority/status 非法值回落默认、sortOrder NaN→0、completedAt≤0→null、duration/size/positionMs 负值归零 | `RestoreSanitizationTest`（先红后绿）+ `FullExportRestoreTest` 回归通过 |

**仍未处理（记录）**：P1-6 release APK 构建/签名/审计（当前仅 debug）；P1-7 输入校验（超长文本、标签重名 UI 反馈、扩展名字符白名单）；P2：Lint 3 warnings、应用图标、文案资源化、无障碍/暗色、AlbumBrowseScreen 死代码、flaky 观察。

## QA 第五轮修复记录（2026-12-14，P1 收敛）

| 优先级 | 问题 | 修复 | 测试证据 |
|---|---|---|---|
| P1-6 | 仅有 debug APK；release 未签名、未审计 | 增加本地 release 签名配置（`keystore.properties` 与 `keystore/` 已加入 `.gitignore`，私钥不入库）；`assembleRelease` 产出 `app-release.apk` | `apksigner verify` 通过（v2，1 signer，RSA 4096）；`aapt2 dump permissions` 仅保留 AndroidX 内部 `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`，无网络权限；`aapt2 dump xmltree` 确认仅 `MainActivity`（launcher）与受 `android.permission.DUMP` 保护的 `ProfileInstallReceiver` 为 exported，debug 测试 Activity 未进入 release；`:app:lintRelease` 0 errors / 3 warnings；`:app:testDebugUnitTest` 回归通过 |
| P1-7 | 输入缺少长度上限；标签重名无 UI 反馈；缓存扩展名未做字符/长度白名单 | 新增统一输入限制：名称 100 字符、时间轴笔记 2,000 字符、富文本笔记 10,000 字符；领域层拒绝空白/超长输入，UI 显示计数并禁用非法提交；标签管理页与视频详情页对重名/非法名给出反馈；缓存扩展名仅接受 `[a-z0-9]{1,8}`，非法非空扩展名回退为 `bin` 以走格式拒绝链路 | 先红后绿测试覆盖标签/相簿/计划/自由笔记/全局笔记/时间轴笔记/富文本/扩展名校验；`:app:testDebugUnitTest` 126/126、`:app:connectedDebugAndroidTest` 163/163、debug/release Lint 0 errors / 3 warnings、release 签名审计通过 |

> 签名密钥保存在本机 `keystore/my-dance-life-release.jks`（已忽略，不提交）。后续升级必须沿用同一密钥，否则侧载覆盖安装会因签名不一致失败。

> P1-7 输入限制为防御性产品上限；既有历史数据不会删除或截断，仅在新增/编辑时拒绝越界输入。

## QA 第五轮 P2 部分处理（2026-12-15）

| 项目 | 状态/处理 | 验证证据 |
|---|---|---|
| 应用图标 | ✅ 已有自适应图标资源（v26 与 v33 monochrome 变体），Manifest 已引用 `@mipmap/ic_launcher` | `ManifestPermissionTest#appDeclaresLauncherIconAndDisablesBackup` 通过；release APK 清单审计确认 `android:icon` 存在 |
| Android 12+ 备份/设备迁移 | ✅ 新增 `xml/data_extraction_rules.xml`，对 cloud backup 与 device transfer 全域名排除；Manifest 设置 `allowBackup=false`、`fullBackupContent=false`、`dataExtractionRules` | `ManifestPermissionTest#appProvidesDataExtractionRules` 通过；release APK 清单审计确认 `dataExtractionRules` 与 `fullBackupContent=false` 存在 |

**仍待处理的 P2（未擅自删除）**：

- Lint 3 warnings：`mipmap-anydpi-v26` 目录冗余、`R.string.app_ready` 未使用、v26 自适应图标缺少 monochrome。
- 中文文案资源化、无障碍/暗色模式验证、`AlbumBrowseScreen` 死代码清理、早期记录的真机 Compose flaky 观察。
- 清理 `mipmap-anydpi-v26`、删除未使用字符串和死代码属于删除/移动文件操作，按约束需用户明确同意后执行。
- 发布迁移风险：真机此前安装的是 debug 签名 APK，新 release APK 使用独立 release 密钥，不能直接覆盖升级；为避免删除本地数据未执行卸载，需用户确认后续签名/升级策略。
- 工具稳定性：多 Lint 任务并行时曾出现 Android Lint 自身 Kotlin FIR 分析崩溃；改用 `--no-parallel` 后 0 errors，后续 CI/交付验证建议串行运行 Lint。

## QA 第六轮修复记录（2026-12-15，P0/P1 最小修复）

| 优先级 | 项 | 修复 | 测试证据 |
|---|---|---|---|
| P0-4 | `onStop` 可在数据库健康状态未知时触发导出 | `requestMetadataExport()` 仅在 `databaseHealthy == true` 时导出；启动期导出走已确认完整性检查后的私有入口 | `AppMetadataExportGateTest` 先红后绿（先确认健康状态未知会写出备份，修复后不写） |
| P0-3 | 恢复门禁只看视频数、失败无反馈、最新备份写入失败不回退、无可解码备份仍删库 | `RestoreGate` 改为任意用户内容为空；`MetadataRestorer` 遍历旧备份并跳过不安全/不支持 schema；`DatabaseRecoveryCoordinator` 先预检可解码备份；设置页/损坏库恢复屏显示 `NoBackup`/`Failure` | `RestoreGateIntegrationTest`、`MetadataRestorerTest`（新增 3 项）、`DatabaseRecoveryCoordinatorTest`、`RestoreFailureFeedbackTest` 先红后绿 |
| P0-2 | SAF 批量导入预复制整个批次、失败静默跳过、缓存半成品残留 | `ImportSource` 改为按需 materialize；`ContentUriResolver` 只查询名称/大小并在单文件 IO 时复制；单文件失败记录到批量失败；`BatchImportCoordinator` 在每个文件（含重复确认后）完成时清理缓存；已知大小时复制前做空间检查 | `ContentUriResolverTest`（新增惰性/失败不残留）、`BatchImportCoordinatorTest`、`ImportChainIntegrationTest`、`RealBatchImportTest` 通过 |
| P0-1 | 活跃视频库默认直接展示视频，未实现相簿视图优先 | 视频库路由初始进入相簿总览；“全部视频”置顶虚拟相簿，用户相簿按树形展示，点相簿进入内容列表，内容页可返回相簿总览；既有内容页相簿管理入口保留 | `AlbumFirstLibraryTest` 先红后绿；`AppLaunchTest`、`VideoLibraryScreenTest` 11 项回归通过 |
| P1-1 | 元数据快照无读事务、导出无互斥、直接写最终文件 | `MetadataSnapshotFactory` 使用 Room 读事务；`App` 导出使用 `Mutex`；`MetadataExporter` 先写 `.tmp` 再改名 | `MetadataExporterTest`、`FullExportRestoreTest` 回归通过 |
| P1-2 | 计划 UI 无法进入“进行中”状态 | 待办计划操作区增加“开始”，调用既有 `PlanStatus.DOING` | `PlanScreenTest#startButtonMovesTodoPlanToDoing` 先红后绿，`PlanScreenTest` 9 项通过 |
| P1-3 | 缩略图全尺寸保存/解码；逐帧预览按 10 条目缓存可能占用大量内存 | 缩略图生成按最长边 320px 等比缩放；逐帧预览缓存改为 12MB 字节预算 | `ThumbnailGeneratorTest#generatedThumbnailIsBoundedTo320Pixels`、`FramePreviewCacheTest#cacheUsesByteBudgetRatherThanTenEntryCap` 先红后绿 |
| P1-4 | 全局笔记并发保存产生多条；自动保存任务在弹窗退出后未取消 | `GlobalNoteDao.replaceForVideo()` 使用 `@Transaction` 原子替换；`GlobalNoteEditor` 离开组合时取消自动保存 | `GlobalNoteUseCaseTest#concurrentSavesLeaveSingleGlobalNote` 从 15 条重复先红后绿；`AutoSaveControllerTest` 增加取消用例 |
| P1-5 | 视频/笔记搜索结果不可滚动 | 两个搜索页结果区改为 `LazyColumn`，使用带类型前缀的唯一 key | `VideoSearchScreenTest`、`NotesSearchScreenTest` 长结果滚动测试先红后绿（期间修复过一次 key 冲突并复跑通过） |
| P1-6 | 恢复输入缺少路径/schema 校验 | `MetadataRestorer` 仅接受 schemaVersion 1..3 与安全 `storedName`（无路径分隔符/控制字符/`.`/`..`），不合法备份回退旧备份 | `MetadataRestorerTest` 两项新增用例先红后绿；帧率 NaN 消毒测试在 Room 绑定下通过 |
| P1-7 | 启动协调器异常会使 App 永久停在“正在检查数据…” | 完整性/数据库读取失败返回不可用；孤儿扫描/导出辅助步骤失败不阻断主库启动 | `StartupCoordinatorTest` 两项新增用例先红后绿 |
| P1-8 | 富文本后设颜色不覆盖先前颜色 | `RichTextHtml` 对同一字符取后设的颜色/字号 | `RichTextStylerTest#laterColorOverridesEarlierColorOnSameRange` 先红后绿，`RichTextHtmlTest` 回归通过 |

**本轮最终验证**：JVM `134/134`、真机 instrumentation `177/177`、debug/release 编译与 Lint 通过（debug 0 errors/2 warnings、release 0 errors/3 warnings）。

**仍未处理（已记录，未顺手扩大范围）**：

- 搜索输入快速变化时，异步查询仍可能乱序覆盖最新结果；需要请求取消/序号保护。
- 删除视频的 `DeleteVideoResult` 仍被 UI 忽略；`detailFrames` 未随删除清理，也未纳入孤儿扫描。
- 整片循环/A-B 循环时时间轴气泡只显示一次；VFR/高帧率逐帧、关键帧吸附实际效果仍缺少真实规格验证。
- 去重弹窗等待期间取消导入时，`pendingDuplicate`/`pendingDecision` 清理仍需补强。
- Room Schema 仍缺少 `global_notes.videoId` 唯一索引、`albums.parentId` 自引用外键等约束；如要补需新增 v3→v4 迁移，不能直接改 schema。
- `MetadataRestorer` 在最新备份格式合法但最终 DB 写入因 I/O 失败时已回退旧备份；仍存在“先删除损坏库再写入”的极端窗口，后续可评估临时库预恢复再切换。
- 既有 Lint warnings/中文文案资源化/无障碍/暗色/死代码/删除类操作仍按你的删除约束等待确认。
- 仍未补 Activity 级完整主链路 E2E、500MB/4K 真机端到端验收和 16 条手工正反例本轮复验；`AutoSaveControllerTest` 曾在并发 Gradle 运行中出现一次时序抖动，单独复跑及全量复跑均通过，继续记为测试稳定性观察项。

## QA 第七轮收尾修复（2026-12-15）

| 项 | 修复 | 验证证据 |
|---|---|---|
| 搜索请求乱序覆盖 | 新增 `LatestCoroutineLauncher`，视频库/笔记搜索每次输入取消旧请求；离开搜索结果时也取消请求 | `LatestCoroutineLauncherTest` 两项通过；搜索页面回归通过 |
| 删除结果 UI 反馈与关联文件清理 | `DeleteVideoUseCase` 支持缩略图/detailFrames 关联文件清理与隔离；`VideoLibraryRoute` 展示 `Quarantined`/`Failure` 反馈；`OrphanScanner` 增加 detailFrames 孤儿扫描；`App` 传入 detailFrames 目录 | `DeleteVideoUseCaseTest` 两项新增用例、`OrphanScannerTest#quarantinesOrphanedDetailFrames`、`VideoLibraryScreenTest#showsDeleteFailureMessage` 通过 |
| 循环播放时间轴气泡 | 新增 `PlaybackLoopResetPolicy`，整片回绕和 A-B 回跳时清空已显示笔记集合，使时间轴气泡可再次出现 | `PlaybackLoopResetPolicyTest` 3 项通过；`PlayerScreenTest` 全量真机回归通过 |
| 自动保存测试不稳定 | `AutoSaveController` 注入可等待 debounce 钩子；测试改用 `CompletableDeferred` 精确控制取消/重排，不降低断言 | `AutoSaveControllerTest` 4/4 通过；本轮两次 fresh JVM 全量均通过 |

**本轮最终验证**：JVM `142/142`、真机 instrumentation `178/178`、debug/release 编译通过、Lint 0 errors（debug 2 warnings / release 3 warnings）；最新 release APK 已重新安装并冷启动成功。

**仍未处理的残余项**：

- `global_notes.videoId` 唯一索引、`albums.parentId` 自引用约束等 Room schema 约束；需要独立评估 v3→v4 迁移，不能直接改已有 schema。
- 损坏库恢复仍存在“预检可解码备份后、最终 DB 写入因 I/O 失败”的极端窗口；建议后续用临时库预恢复成功后切换。
- VFR/高帧率逐帧精度、A 点关键帧吸附的实际帧位置仍缺少真实规格证据。
- 去重弹窗等待期间取消导入的 pending 状态清理仍需补强。
- `MetadataExporter` 写 `.tmp` 中途异常时的临时文件清理未单独测试。
- Lint warnings、中文文案资源化、无障碍/暗色模式、死代码/删除类操作仍需处理；文件删除/移动按约束等待用户明确同意。
- Activity 级完整主链路 E2E、500MB/4K/HEVC/MOV 真机端到端验收和 16 条手工正反例仍未在本轮完整复验。

## QA 第八轮收尾修复（2026-12-15）

| 项 | 修复 | 验证证据 |
|---|---|---|
| 去重弹窗等待期间取消导入 | 新增 `PendingImportDecision` 统一管理重名决策；取消时向等待协程发送 false 并清空 `pendingDuplicate` | `PendingImportDecisionTest`、`BatchImportCoordinatorTest` 通过 |
| 导出临时文件中途失败残留 | `MetadataExporter` 写 `.tmp` 发生异常时删除临时文件；保留原子改名成功路径 | `MetadataExporterTest#removesTemporaryFileWhenWritingFails` 通过 |

**最终验证**：JVM `144/144`、真机 instrumentation `178/178`、debug/release 编译通过、Lint 0 errors（debug 2 warnings / release 3 warnings）；最新 release APK 已重新安装并冷启动成功。

**仍需后续处理的非本轮代码项**：

- Room Schema 的 `global_notes.videoId` 唯一索引、`albums.parentId` 自引用约束及相应 v3→v4 迁移。
- 损坏库恢复“预检可解码后、最终写入 I/O 失败”的极端窗口。
- VFR/高帧率逐帧精度与 A 点关键帧吸附的真实规格证据。
- 既有 Lint warnings、中文文案资源化、无障碍/暗色、死代码清理；文件删除/移动按约束等待用户确认。
- Activity 级完整主链路 E2E、500MB/4K/HEVC/MOV 真机端到端验收和 16 条手工正反例复验。

## QA 第十一轮交付阻断项修复（2026-12-15）

| 优先级 | 项 | 修复 | 验证证据 |
|---|---|---|---|
| P0 | 时间轴笔记不能直接点击跳转播放 | 视频详情页时间轴笔记行支持点击跳转；播放器笔记列表增加“跳转”按钮、精确 seek 并更新播放位置；路由传递 `pendingSeekMs` | `VideoDetailScreenTest#timelineNoteClickReportsPositionTarget`、`PlayerScreenTest#noteListJumpSeeksToNoteAndClosesDialog`、`PlayerScreenTest#startsAtRequestedPositionForTimelineDeepLink`、`TimelineNoteNavigationActivityTest#timelineNoteClickInDetailOpensPlayerAtNotePosition`（先红后绿） |
| P1 | 练习计划搜索结果只弹只读对话框 | 笔记子 Tab 状态上移到 `MyDanceLifeApp`；`FreeNotesRoute` 点击计划回调导航到练习计划 Tab；`PlanScreen` 定位对应计划并打开其编辑内容 | `PlanScreenTest#focusedPlanOpensMatchingPlanDetailForEditing`、`PlanSearchNavigationActivityTest#planSearchHitNavigatesToMatchingPlanInPracticeTab`（先红后绿）；`NotesScreenTest`、`AppNavigationTest` 回归通过 |
| P1 | 系统返回键/全面屏手势直接退出 Activity | 为播放器、视频详情、双搜索、设置、标签、隔离区、视频库相簿内容页、批量导入补齐 `BackHandler`，弹窗优先关闭 | `SystemBackNavigationTest` 9/9（先红后绿，含批量导入页单独红灯复核） |
| P1 | SAF 导入空间检查未计入缓存副本，未知大小先复制后检查 | 新增 `SpacePolicy.canImportFromSaf` 同时覆盖缓存副本与目标副本；`ContentUriResolver` 分块检查剩余空间并清理半成品；`VideoLibraryRoute` 映射 `INSUFFICIENT_SPACE` | `SpacePolicyTest#safImportAccountsForCacheAndTargetCopies`、`ContentUriResolverTest#rejectsSafCopyWhenCacheAndTargetCopiesCannotBothFit`（先红后绿）；构建与全量回归通过 |
| P1/P2 | A 点关键帧吸附立即读取异步 seek 结果，未保证落到关键帧 | 新增 `KeyframeResolver` 使用 `MediaExtractor` 找最近同步帧；IO 线程解析后回主线程操作 ExoPlayer；显示 A 点位置 | `KeyframeResolverTest` 2 项、`PlayerScreenTest#keyframeSnapUpdatesAPositionToNearestSyncFrame`（先红后绿；期间修复了 ExoPlayer 后台线程访问问题） |
| P2 | 正常库启动初期 Flow 为空时可能短暂暴露恢复入口 | 新增 `DatabaseContentProbe` 直接查询内容；`RestoreGate.evaluate` 支持 `contentLoaded`；设置页打开/从隔离区返回/恢复后刷新并带世代号防乱序 | `RestoreGateTest#unavailableWhileDatabaseContentIsStillLoading`、`DatabaseContentProbeTest` 5 项（先红后绿）；`RestoreGateIntegrationTest`、`RestoreFailureFeedbackTest` 回归通过并清理遗留测试数据 |
| P2 | 全量 instrumentation 首次运行出现 4 项 Compose 宿主间歇失败 | 新增 `ComposeTestWaits`，等待根节点时捕获未挂载异常并重试；Activity/关键 Compose 测试统一使用；仍以 5 秒超时失败 | 连续两轮全量真机 instrumentation：`210/210`、`210/210`，0 failures / 0 skipped |

**本轮 fresh 验证**：

- JVM 单元测试：`147/147` 通过（0 failures / 0 errors / 0 skipped）。
- 真机 instrumentation（PLA-AL10 / HarmonyOS 4.3）：连续两轮全量 `210/210` 通过（0 failures / 0 errors / 0 skipped）。
- `:app:assembleDebug :app:assembleRelease`：成功。
- `:app:lintDebug :app:lintRelease --rerun-tasks --no-parallel`：0 errors；debug 2 warnings、release 3 warnings（均为既有非阻断资源/图标 warning）。
- Release APK：8.6 MB，SHA-256 `6e1144d6a74196336e03cf47938bb1e2780864e1ec090c96fc80bde3765cb91e`；`apksigner` v2 签名有效（RSA 4096），无网络权限。
- 最终 release APK 已通过 `adb install` 安装至真机；`adb shell am start -W` 冷启动 `Status: ok / LaunchState: COLD / TotalTime: 282ms`，进程存活、`MainActivity` 为当前焦点，logcat 无 `FATAL EXCEPTION`。

**剩余非阻断项（未在本次改动中扩大范围）**：

- 既有 Lint warnings（`mipmap-anydpi-v26` 冗余目录、未使用 `R.string.app_ready`、缺少 monochrome 图标）；未使用资源清理涉及删除操作，等待用户明确同意。
- 方案设计 v1.4 中搜索结果的“摘要高亮”和“时间轴命中按视频聚合”仍与当前逐条展示实现存在差异，属于此前标注但未确认的展示假设，未擅自修改。
- 标签/相簿管理弹窗在极大数量下未做滚动；`positionMs` 负值、视频 `originalName` 超长、空自由笔记、搜索超长、标签并发创建、损坏备份相簿环等 P2/P3 边界校验仍可后续加固。
- 500MB/4K/HEVC/MOV、VFR/高帧率真实播放与逐帧精度的多规格人工素材验收仍需继续保留；自动化现有素材为 `sample.mp4` 与 500MB 复制测试。

## QA 第十轮交付阻断项收敛（2026-12-15）

| 项 | 修复 | 验证证据 |
|---|---|---|
| 删除祖先相簿后当前选中子相簿失效 | 新增 `AlbumTreeFlattener.subtreeIds`；递归删除时计算整棵被删子树，当前选中项属于子树则重置回相簿总览 | `AlbumTreeFlattenerTest#subtreeIdsIncludesRootAndAllDescendants`、`VideoLibraryRoute` 编译与真机套件回归 |
| `global_notes.videoId` 缺少唯一约束及迁移去重语义 | Room schema 升级 v4，`videoId` 建唯一索引；新增 `MIGRATION_3_4`，按 `updatedAt DESC, id DESC` 保留最新全局笔记，再建唯一索引 | `MigrationTest#migratesV3ToV4DeduplicatesGlobalNotesByLatestUpdatedAtAndAddsUniqueIndex`（先红后绿） |
| `albums.parentId` 自引用完整性约束缺失 | `AlbumEntity` 增加自引用外键 `ON DELETE SET NULL`；`MIGRATION_3_4` 清理孤儿 `parentId` 后重建表，并保留原相簿 ID 与 `video_albums` 归属 | `MigrationTest#migratesV3ToV4PreservesAlbumsAndAddsSelfForeignKey`（验证数据保留、外键生效）；`FullExportRestoreTest#restoresNestedAlbumsRegardlessOfParentOrder` |
| 损坏库恢复“先删损坏库、再提升失败”可能永久丢恢复候选 | 改为先用临时库 `TRUNCATE` 模式预恢复，关闭后通过 `DatabasePromoter` 原子替换目标库并清理旧 sidecar；提升失败时损坏库与已恢复候选库均不删除 | `DatabaseRecoveryCoordinatorTest#promotionFailureLeavesCorruptDatabaseAndRecoveredCandidateUntouched`（先红后绿）、`DatabaseRecoveryCoordinatorTest#recoveryReplacesCorruptFileWithRestoredDatabase`、`DatabasePromoterTest` 2 项 |
| Activity 级主链路 E2E 缺失 | 新增 `MainJourneyActivityTest`，覆盖相簿总览→相簿→视频列表→视频详情→返回→笔记 Tab→自由笔记→练习计划 Tab | 单类及全量真机 instrumentation 通过 |

**本轮 fresh 验证**：

- JVM 单元测试：`145/145` 通过（0 failures / 0 errors / 0 skipped）。
- 真机 instrumentation（PLA-AL10 / HarmonyOS 4.3）：`187/187` 通过（0 failures / 0 errors / 0 skipped）。
- `:app:assembleDebug :app:assembleRelease`：成功。
- `:app:lintDebug :app:lintRelease --rerun-tasks --no-parallel`：0 errors；debug 2 warnings（其中 1 项为 `R.string.app_ready` 未使用）、release 3 warnings（未使用资源、v26 自适应图标缺少 monochrome 等非阻断项）。
- Release APK：8.6 MB，SHA-256 `6fe8b796bbf5d52ea9928dcca06b781512f2a351881c78065362753260a47f42`；`apksigner` 验证 v2 签名有效（RSA 4096，证书 SHA-256 `b664b42d95ce77b8ae061ea85f41b8b0d6c9099fdfdfb2a3c4bd5fb39f40060b`）；`aapt2 dump permissions` 无网络权限；Manifest 确认 `allowBackup=false`、`fullBackupContent=false`、`dataExtractionRules` 存在，仅 launcher `MainActivity` 与受 `android.permission.DUMP` 保护的组件 exported。

**仍未完成/不作为阻断项的事项**：

- 真机当前安装的是 instrumentation 使用的 debug 包；本轮新 release APK 未覆盖安装，因为安装前需要先卸载 debug 包（属于删除操作，需用户明确同意）。
- Lint warnings、未使用资源清理（需删除权限）、中文文案资源化、无障碍/暗色、死代码清理。
- 500MB/4K/HEVC/MOV 与 VFR/高帧率逐帧精度仍需真实多规格素材人工验收；本轮未新增此类素材验证。

## QA 第九轮最终回归修复（2026-12-15）

| 项 | 修复 | 验证证据 |
|---|---|---|
| 旧备份重复全局笔记 | `RoomRestoreVideoStore` 恢复时按 `videoId` 去重，仅保留 `updatedAt` 最新的一条（相同时间按 id 取最大） | `RestoreSanitizationTest#duplicateGlobalNotesAreDeduplicatedDuringRestore` 通过；恢复全量 3/3 通过 |
| 真机长套件资源稳定性 | `FramePreviewCacheTest` 从连续解码 20 帧调整为 11 个不同帧，仍严格超过旧 10 条目上限并验证字节预算，降低系统杀进程风险 | 单独运行及最终全量真机 `179/179` 通过 |

**最终验证**：JVM `144/144`、真机 instrumentation `179/179`、debug/release 编译通过、Lint 0 errors（debug 2 warnings / release 3 warnings）；release APK v2 签名有效、无网络权限、已安装真机并冷启动成功。

**仍保留为交付后增强/验收项**：

- Room `global_notes.videoId` 唯一索引、`albums.parentId` 自引用约束需要单独 v3→v4 迁移；当前应用写入路径已用 `@Transaction` 替换并在恢复时去重。
- 损坏库恢复在“预检可解码后、最终 DB 写入 I/O 失败”的极端窗口仍存在。
- VFR/高帧率逐帧精度和 A 点关键帧吸附需要真实规格素材进一步验收。
- Lint warnings、中文文案资源化、无障碍/暗色、死代码清理；文件删除/移动按约束等待用户确认。
- Activity 级完整主链路 E2E、500MB/4K/HEVC/MOV 真机端到端验收和 16 条手工正反例复验。
