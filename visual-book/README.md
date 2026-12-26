# SICM 可视化读本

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

```clojure
(in-ns 'sicm-book)
(reset! !scene (book/scene "2.9.1"))
(swap! !scene assoc :params [3 0.055])
(book/evaluate @!scene)
(reset! !scene (book/scene "3.9"))
(swap! !scene assoc :params [0.28 38])
(take 6 (iterate (partial m/standard-map 0.28) [0.3 0.4]))
```

`!scene` 的键是六章版节号或 S1 到 S10 的专题号, 参数依次匹配滑块. 传入滑块范围内且符合步长的数值. 浏览器的沙箱页面只通过消息交换章节、模型与参数. Clerk 使用同步 atom, 在 JVM 上重算内置算式. 编辑过的算式只由页面的有限算术解释器求值. 笔记还演示 Emmy 推导谐振子方程, 用 Clojure 计算双摆能量、Hénon-Heiles 截面和标准映射的逆.

- `src/sicm/models.cljc` 提供可单独调用的 RK4、双摆、自由刚体、截面、辛变换、映射与驱动摆函数.
- `resources/web/physics.js` 和绘图模块负责浏览器独立运行的数值模型与 Canvas 投影. 双摆和刚体用 RK4, Hénon-Heiles 截面用速度 Verlet 与过零插值. 开普勒轨道用偏近点角求解. 平均势、快陀螺、微扰展开均有各自的近似范围.
- `resources/{guide,models,cells,exercises}.txt` 维护两端共享的课目、参数、算式和提示. 章节对照在 `resources/web/content.js`. `index.html` 由这些源文件生成, 请在修改后重建.

## 在本机加入个人译稿

在阅读设置中选择含 `sicm.org` 和 `sicm_images/` 的父目录. 也可只载入 Org. 载入后可保存嵌入译稿的个人 HTML. 目录匹配针对本项目的六章版结构, 无通用 Org 导出功能. 公共单页默认用 TeX 源码显示导入的公式.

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
# 仅在已生成完整个人版时执行
node test/reader.cjs build/SICM-local.html
```

DOM 测试遍历两套目录、练习定位、参数计算、画布与同步消息. 私人版另查原图、代码块、题目和公式. 只向测试脚本传入自己构建的可信 HTML.
