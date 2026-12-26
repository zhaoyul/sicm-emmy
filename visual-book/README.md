# SICM 可视化读本

## 用 Clojure 学 Emmy

[课程首页源码](notebooks/emmy_index.clj) · [全部课堂笔记](notebooks/emmy_course)

在仓库根目录执行以下命令. 需要 JDK 17 或更新版本及 Clojure CLI. 首次启动要下载依赖.

```sh
cd visual-book
clojure -M:emmy
```

打开 [课程首页](http://127.0.0.1:7781/), nREPL 在本机 7881. 端口冲突时可用 `clojure -M:emmy 7791 7891`. 若已通过 `clojure -M:start` 启动 SICM, 可直接使用[同一服务中的课程目录](http://127.0.0.1:7780/notebooks/emmy_index). 两个入口都可以在读本和教程之间跳转. 单文件 HTML 仅包含原有 SICM 实验.

课程使用 Emmy 0.32.0, 共 12 课、36 个独立参数实验和 12 道即时反馈题. 首页另有一个微分示范. 每一课都能单独求值. 打开代码旁的复算区, 可以查看实际参数和 Emmy 的表达式树. 在独立 REPL 中先执行 `(require '[emmy.env :as e])`, 再复制对应的函数定义和调用式.

| 课 | 课堂问题 | 主要 API |
| --- | --- | --- |
| [1. 数与符号](notebooks/emmy_course/e01.clj) | 同一段代码如何同时计算分数和多项式? | e/+  ·  e//  ·  simplify |
| [2. 函数也能参加运算](notebooks/emmy_course/e02.clj) | 先弄清楚两个函数相乘和复合各表示什么. | comp  ·  e/*  ·  literal-function |
| [3. 向量、对偶与矩阵](notebooks/emmy_course/e03.clj) | 从力做功出发, 看乘法的结果由什么决定. | up  ·  down  ·  matrix-by-rows |
| [4. 把导数当作函数](notebooks/emmy_course/e04.clj) | 从一条切线走到复合函数和二阶导数. | D  ·  自动微分  ·  差分 |
| [5. 多元微分与方向](notebooks/emmy_course/e05.clj) | 如何从一个点的导数预测沿任意方向的变化? | partial  ·  D-as-matrix |
| [6. 用级数逼近函数](notebooks/emmy_course/e06.clj) | 逐项取出系数, 看有限多项式在哪里可靠. | taylor-series  ·  series:sum |
| [7. 数值积分](notebooks/emmy_course/e07.clj) | 用面积、原函数和步长三种办法核对一个积分. | definite-integral  ·  求积误差 |
| [8. 坐标变换](notebooks/emmy_course/e08.clj) | 极坐标下的速度为什么多了一个半径因子? | D  ·  坐标映射  ·  线元 |
| [9. 从路径到运动方程](notebooks/emmy_course/e09.clj) | 把路径装进拉格朗日量, 用方程残差检验它. | Gamma  ·  Lagrange-equations |
| [10. 相空间与守恒量](notebooks/emmy_course/e10.clj) | 给出一份能量函数, 直接算出它生成的运动. | Poisson-bracket  ·  Hamiltonian |
| [11. 从微分方程到轨道](notebooks/emmy_course/e11.clj) | 给定同一初态, 比较数值轨迹、精确解与能量漂移. | state-advancer  ·  辛积分 |
| [12. 单摆的非线性](notebooks/emmy_course/e12.clj) | 把符号推导、数值求解和独立周期检验连成一次实验. | 综合实验  ·  连接 SICM |

例如在 nREPL 执行以下代码, 可以让浏览器中的切线移动到水平切点. 同一服务的标签页共享当前文档与同步参数. 如需同时阅读两份笔记, 分别启动两个服务.

```clojure
(require '[nextjournal.clerk :as clerk])
(clerk/show! "notebooks/emmy_course/e04.clj")
(reset! emmy-course.e04/!slope [1])
(emmy-course.e04/slope 1)
```

运行 `clojure -M:test` 会检验课程路由、每课同步单元、代表性数值与原有读本. 教程使用原创建模示例, 不需要书稿或图像.

## 离线力学读本

[下载单文件 index.html](https://github.com/zhaoyul/sicm-emmy/raw/refs/heads/main/visual-book/index.html) 后用浏览器打开. 如果浏览器只显示源码, 请保存为 HTML 或直接下载仓库, 再双击 `visual-book/index.html`. 页面无需服务器、JVM、CDN 或在线字体.

从前言的双摆开始. 两条轨迹的上杆初角只差 0.001 弧度. 暂停后拖动时间轴, 在右图找到末端距离第一次明显增长的时刻. 再切换到小角度对照组. 这个时间尺度随初始条件改变, 单次有限时长的轨迹分离不足以证明混沌.

## 阅读路线

| 译稿节号 | 现象 | 建议的操作 |
| --- | --- | --- |
| 1.1, 1.4 | 作用量为什么取驻值 | 调节试探路径, 再增加折线段数, 比较连续和离散作用量 |
| 1.7, 1.12 | 数值误差与初值敏感性 | 观察不同积分法的能量漂移, 再比较邻近双摆轨迹 |
| 2.9.1 | 自由刚体翻转 | 切换初始主轴, 拖动左侧立体图, 对照体坐标中的角动量 |
| 3.6.1, 3.6.3 | 如何取庞加莱截面 | 比较固定驱动相位采样与自治系统正向过零采样 |
| 3.9, 4.3 | 相空间结构 | 把 K 从零逐渐调大, 观察岛链, 追踪稳定与不稳定流形 |
| 5.2, 5.8, 5.11 | 什么量保持不变 | 对照变换前后的相面积, 再比较不同分裂方法 |
| 6.3, 6.4.5 | 拍频与倒立摆 | 比较解析包络和载波, 再核对快驱动轨迹与平均有效势 |
| 7, 8, 9 | 记号、Scheme 和读书笔记 | 区分函数复合与乘法, 用可编辑的算式核验结果 |

- 左侧切换六章版与第二版主题对照. 键盘用左右方向键翻节, 空格暂停, `/` 搜索. 实验目录提供 63 张预览. 立体图可拖动转向, 双击复位.
- 地址片段如 `index.html#1/2.9.1` 和 `index.html#2/3.6.4` 可直达对应版次. 书签、字号和阅读记录保存在本机浏览器允许的本地存储中. 隐私模式和部分文件预览器可能限制存储.
- 每节包含引导问题、观察建议和相关实验. 多个章节会从不同角度使用同一模型. 图下可编辑 Clojure 前缀算式, 复制到 REPL, 导出当前帧或打印本节.

## 范围和来源

Gerald Jay Sussman 与 Jack Wisdom 的 *Structure and Interpretation of Classical Mechanics* 是本项目的阅读主线. 第一版另有 Meinhard E. Mayer 参与. 对照 [MIT Press 第二版目录](https://mitp-content-server.mit.edu/books/content/sectbyfn/books_pres_0/9579/sicm_edition_2.zip/toc.html) 与 [第二版练习索引](https://mitp-content-server.mit.edu/books/content/sectbyfn/books_pres_0/9579/sicm_edition_2.zip/appendix001.html).

- 六章版共 128 个阅读单元, 包括 118 个编号小节、前言、六个章首、两个附录和笔记. 加上 10 个第二版补充专题, 共有 138 条独立导读.
- 第二版视图按七章及附录提供 135 个导航位置, 包含前言. 两个视图共享内容. 在第二版视图里, 正文、图号与题号沿用匹配的六章版, 个别主题只提供原创补充实验.
- 六章版有 123 条解题提示, 包括对译稿中三个缺号 1.37、5.9 和 5.26 的补充. 提示给出解题思路或局部检验, 不提供整套标准答案.
- 仓库包含原创可视化导读、模型、算式、提示、加载器与测试. 全文、原始图片、KaTeX 发行文件及其他个人笔记由读者在本机按需加入. 原书 Scheme 保留原样. 图中演示、近似条件与单位以实验说明为准.

## Clojure, Emmy 与 Clerk

从仓库根目录进入本模块. 首次使用 Clojure CLI 时需要下载依赖.

```sh
cd visual-book
clojure -M:start
```

打开 [http://127.0.0.1:7780](http://127.0.0.1:7780). 用编辑器连接本机 nREPL 7880. 改端口可运行 `clojure -M:start 7781 7881`. 按 Ctrl+C 停止.

### 笔记里的独立实验

[notebooks/sicm_book.clj](notebooks/sicm_book.clj) 直接把小节选择、公式、参数、画布、观察问题、可执行算式、JVM 计算结果和习题分成不同的 Clerk 输出. 整个笔记共 18 组, 每组有独立的 `::clerk/sync` atom. 顶部的导读可以定位 138 条内容, 下方按主题分组切换 63 种模型. 改一组的参数不会重置其他组的时间、视角和滑块.

- 画布内的播放、单步与拖动仅影响该图. 离屏图像暂停并释放轨迹与位图, 返回时从原来的时间位置继续.
- 滑块先在浏览器里更新画布, 停下约 110 ms 后将数值同步给 JVM, 重新生成 Clojure 算式及对照值. 图下显示的 `let` 可以复制到独立 REPL.
- 双摆、谐振子、自由刚体、过零截面、标准映射、辛变换与对称分裂还配有独立的 Clojure 或 Emmy 验算代码.

| 实验 | 同步 atom |
| --- | --- |
| 全书定位与双摆 | `!scene` |
| 拉格朗日力学 | `!action`, `!motion`, `!orbit`, `!rolling` |
| 刚体 | `!axes`, `!rigid` |
| 哈密顿力学 | `!hamilton`, `!section`, `!mapping` |
| 相空间结构 | `!chaos`, `!islands` |
| 正则变换 | `!canonical`, `!evolution` |
| 微扰理论 | `!perturb`, `!resonance` |
| 附录与第二版补充 | `!notation`, `!extra` |

在 nREPL 中操作两个互不影响的实验. 切换小节时用 `book/scene` 设置节号及对应的全套默认参数. 传入参数的顺序、范围和步长与该图的滑块一致.

```clojure
(in-ns 'sicm-book)
(reset! !rigid (book/scene "2.9.1"))
(swap! !rigid assoc :params [3 0.055])
(reset! !mapping (book/scene "3.9"))
(swap! !mapping assoc :params [0.28 38])
(mapv book/evaluate [@!rigid @!mapping])
(take 6 (iterate (partial m/standard-map 0.28) [0.3 0.4]))
```

### 在其他 Clerk 笔记中复用

先引入 `[sicm.viewer :as v]`, `[sicm.book :as book]` 和 `[nextjournal.clerk :as clerk]`. 在笔记顶部调用一次 `(v/setup)`. 下面每条表达式都能单独成为一个 Clerk 输出, 可按授课需要选择.

```clojure
^{::clerk/sync true}
(defonce !orbit (atom (book/scene "1.8")))

(v/selector #'!orbit "1.8" "1.9")
(v/equation @!orbit)
(v/controls #'!orbit)

^{::clerk/width :wide}
(v/plot #'!orbit)

(v/observation @!orbit)
(v/expression @!orbit)
(v/result @!orbit)
(v/exercises @!orbit)
```

`resources/equations.edn` 保存 63 组 KaTeX 公式和实验提示. `src/sicm/viewer.clj` 负责 Clerk 单元, `resources/web/clerk-plot.js` 负责每幅图的生命周期. 笔记直接使用数值和绘图函数, 无需加载独立 HTML 阅读器.

- `src/sicm/models.cljc` 提供可单独调用的 RK4、双摆、自由刚体、截面、辛变换、映射与驱动摆函数.
- `resources/web/physics.js` 和绘图模块负责浏览器独立运行的数值模型与 Canvas 投影. 双摆和刚体用 RK4, Hénon-Heiles 截面用速度 Verlet 与过零插值. 开普勒轨道用偏近点角求解. 平均势、快陀螺、微扰展开均有各自的近似范围.
- `resources/{guide,models,cells,exercises}.txt` 维护两端共享的课目、参数、算式和提示. 章节对照在 `resources/web/content.js`. `index.html` 由这些源文件生成, 请在修改后重建.

## 在本机加入个人译稿

**Clerk** 默认只展示公开导读. 将个人的 `sicm.org` 和 `sicm_images/` 放到本机 `resources/book/` 下, 用 `clojure -J-Dsicm.book.local=true -M:start` 启动. 在需要的位置点击 "阅读本节译文", 本节的段落、公式、Scheme 和插图才会加载到相应的 Clerk 单元中. 本地模式仅供自己使用, 请勿分享该会话或导出含私人内容的笔记.

**单文件阅读器** 在阅读设置中选择含 `sicm.org` 和 `sicm_images/` 的父目录. 也可只载入 Org. 载入后可保存嵌入译稿的个人 HTML. 目录匹配针对本项目的六章版结构, 无通用 Org 导出功能. 公共单页默认用 TeX 源码显示导入的公式.

若要离线排版公式, 可用 Python 3 将本地 KaTeX 的 dist 目录一并打包. dist 应包含 min.js、min.css、fonts 目录, 并在本目录或上级提供 LICENSE. 可选 `--emmy` 指向本地的 Emmy 拓展实验单页.

```sh
python3 scripts/private.py /path/to/sicm.org \
  --katex /path/to/katex/dist \
  --emmy /path/to/Emmy-Lab.html \
  --out build/SICM-local.html
```

打包器要求 118 个编号小节与 98 个 Figure PNG. 本地导入器识别 92 处图片链接, 将另外 6 张按编号补在对应小节末尾. 加载时不执行译稿中的 Scheme 代码. 个人版本请留在被忽略的 build 目录或仓库外. 公开构建只读指定公开资源.

## 重建与测试

```sh
clojure -M:build
clojure -M:test
node test/numeric.cjs
```

JVM 测试验证内容映射、构建一致性、双摆和刚体守恒量、截面、映射可逆性及面积. Node 核心测试检查 63 个实验的默认值、参数下限、上限与对照组, 分别取 3 帧, 并读入 JVM 的默认算式结果作交叉验证.

完整 DOM 测试可选用 Node.js 22 或更新版本, jsdom 26 和 @napi-rs/canvas. 在本目录临时安装依赖后运行以下命令.

```sh
npm install --no-save --no-package-lock jsdom@26 @napi-rs/canvas
node test/reader.cjs
node test/bridge.cjs
node test/plot.cjs
# 仅在已生成完整个人版时执行
node test/reader.cjs build/SICM-local.html
```

Clerk 测试核验 18 个同步变量、章节覆盖、公式、独立重算和本地阅读开关. 画布测试覆盖 63 种模型、多实例隔离和离屏清理. DOM 测试遍历两套目录、练习定位、参数计算、画布与同步消息. 私人版另查原图、代码块、题目和公式. 只向测试脚本传入自己构建的可信 HTML.
