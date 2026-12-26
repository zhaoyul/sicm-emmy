# Emmy 可计算的微世界

先打开 [lab.html](src/microworlds/lab.html). 在 GitHub 文件页选择 Download raw file, 然后双击下载的 HTML. 页面可离线运行, 只有视频和源码链接会访问网络. 如需同时查看符号推导, 在本目录运行 `clojure -M:lab`, 打开 [Clerk](http://127.0.0.1:7777). 首次启动需要联网下载 JVM 依赖.

## 建议先试三组对照

1. 单摆. 取 ℓ = 1, g = 9.8, 初始角 0°. 把初始角速度从 6 调到 7 rad/s. 临界值为 2√(g/ℓ) ≈ 6.261. 注意相图在 ±π 处换边, 角速度并没有突然改变.
2. 四次势阱. 默认质量 1, 起点 −2, 势垒为 4. 初速取 1 时能量为 0.5, 留在左阱. 初速取 3.1 时能量为 4.805, 可以穿过中间的势垒. 只改 γ, 比较轨迹和总能量.
3. 环面. 先看 (2,3) 环面结, 再切到环面测地线. 后者只给起点和切向速度. 把发射角从 0° 增加到 90°, 对比外赤道和截面圆. 浅色轨迹是前 12 秒的数值预测, 小球显示当前时刻.

## 场景与演讲的对应关系

主要参考 Sam Ritchie 在 [Clojure/Conj 2023](https://www.youtube.com/watch?v=B9kqD8vBuwU) 和 [Strange Loop 2023](https://www.youtube.com/watch?v=Jv2JgzAl5yU) 的演讲, 另参考 Tovieye Ozi 的 [Automatic Differentiation in Clojure with SICMUtils](https://www.youtube.com/watch?v=kp-4WuyDGww). 对照作者公开的 [Conj 演示目录](https://github.com/sritchie/clojure-conj-2023) 和 [Strange Loop 演示目录](https://github.com/sritchie/strange-loop-2023). 采用独立实现, 未嵌入视频或复制幻灯片. 对应关系以讲者公开的 Notebook 和视频说明为依据, 不标未经核实的时间码.

| 实验 | 调整和观察 | 对应示例 |
| --- | --- | --- |
| 01 单摆相图 | 初角, 角速度, 摆长, 重力. 蓝线表示分界轨道 | [Phase Portrait](https://github.com/sritchie/clojure-conj-2023/blob/main/notebooks/conj/phase_portrait.clj) |
| 02 四次势阱 | 初值, 质量, α, β, γ. 观察能量线和相轨迹 | [Quartic Well](https://github.com/sritchie/clojure-conj-2023/blob/main/notebooks/conj/quartic_well.cljc) |
| 03 桌面引力 | 在画布拖动设定速度. μ = 1, 径向速度为 0, 切向速度为 1 时为圆轨道 | [Beyond the Glass](https://www.youtube.com/watch?v=Jv2JgzAl5yU) 中的桌面实验, 简化成固定中心的平面引力模型, 不控制实体机器人 |
| 04 对偶数 | 拖动 x, 调整 d, 比较导数和方向导数 | [Differential](https://github.com/sritchie/strange-loop-2023/blob/main/notebooks/stl/differential.clj), 以及 re:Clojure 的自动微分讲解 |
| 05 泰勒近似 | 改变最高次数, 展开点和取样点. 观察截断误差 | [Taylor Series](https://github.com/sritchie/clojure-conj-2023/blob/main/notebooks/conj/taylor_series.clj) |
| 06 环面结 | 主半径, 管半径和绕数. 最大公因数大于 1 时按参数重复走同一分支 | [Torus Knot](https://github.com/sritchie/clojure-conj-2023/blob/main/notebooks/conj/pq_knot.clj) |
| 07 环面测地线 | 调发射角, 旋转, 缩放. 合并静态曲线和运动小球 | [Toroid](https://github.com/sritchie/clojure-conj-2023/blob/main/notebooks/conj/toroid.clj) 和 [Toroid Sim](https://github.com/sritchie/clojure-conj-2023/blob/main/notebooks/conj/toroid_sim.clj) |
| 08 克莱因瓶 | 改变起点与发射角. 沿用 Klein Bagel 浸入形式 | [Klein](https://github.com/sritchie/strange-loop-2023/blob/main/notebooks/stl/klein.clj) |
| 09 椭球质点 | 改三条半轴, 仰角, 重力和初速. g = 0 且三轴相等时退化成大圆 | [Ellipsoid](https://github.com/sritchie/strange-loop-2023/blob/main/notebooks/stl/ellipsoid.clj) |
| 10 Rule 30 | 点击初始列改变种子, 对比 30, 90, 110. 固定零边界 | [Rule 30](https://github.com/sritchie/clojure-conj-2023/blob/main/notebooks/conj/rule_30.clj) |

## 实现与验证

- [Clerk Notebook](notebooks/emmy_clerk_demo/microworlds.clj) 调用 [Clojure / Emmy 模型](src/microworlds/models.clj), 从拉格朗日量推导单摆和四次势阱方程, 求环面结切向量和椭球约束的导数. 零点的正弦导数序列由 Emmy 算出后传到实验窗口.
- [独立 HTML](src/microworlds/lab.html) 包含原生 Canvas 绘制和 JavaScript 数值模型. 离线模式按正弦的导数循环计算系数. 除泰勒实验的零点导数外, 浏览器中的动画无需 JVM 实时求值. 3D 采用正交投影和透明曲面, 支持拖动旋转、滚轮缩放.
- 常微分方程用四阶 Runge-Kutta 和 1/240 秒固定步长推进. 曲面预测线用 1/90 秒步长. 克莱因瓶由局部度量和二阶方向差分确定加速度, 椭球用直角坐标约束与投影. 桌面引力在碰撞或飞出视窗后暂停. 这些均为教学模拟, 步长有限, 长时间运行会有数值误差.
- 新的 `:lab` 入口只依赖 JVM 侧的 Clerk 和 Emmy, 不需要原示例的 npm 构建. 旧版两个 Notebook 的入口保持不变. 旧的 `:nextjournal/clerk` 别名显式使用与渲染端匹配的 SCI Git 版本. 本实验没有改动旧版 MathBox 或 Three.js 组件.

从仓库根目录运行以下命令. 首次运行需有 JDK, git 和 Clojure CLI. 测试 HTML 需要 Node.js 18 或更高版本.

```sh
cd emmy-clerk-demo
node test/lab.mjs
clojure -M:lab check
clojure -M:lab build
clojure -M:lab serve 7777
```

`check` 先跑 Clojure 测试, 随后加载并交给 Clerk 求值. `build` 输出到 `public/microworlds/`. 只想运行网页可以跳过这些命令. 在浏览器打开本地文件后可给地址加 `#torus`, `#ellipsoid` 等片段选择初始实验.

`test/lab.mjs` 直接读取 HTML 的两段脚本, 测试能量误差、曲面约束、环面结闭合、克莱因瓶接缝、解析对照值和控件行为. 模拟的 Canvas 检查绘制参数是否有限, 无法验证浏览器的实际排版. 手工验收时请在宽屏和窄屏分别检查标签切换、参数变化、单步、暂停、重置和拖动, 并确认浏览器控制台没有报错.
