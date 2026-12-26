(ns sicm.models
  "SICM 的可重复数值实验. 角度用弧度, 默认单位质量与单位杆长.")

(defn sq "求实数平方." [x] (* x x))
(defn- scaled-add "把向量 v 乘 h 后加入 x." [x h v]
  (mapv #(+ %1 (* h %2)) x v))

(defn rk4
  "非自治方程 y'=f(t,y) 的四阶单步, 返回下一状态向量."
  [f h t y]
  (let [a (f t y)
        b (f (+ t (* 0.5 h)) (scaled-add y (* 0.5 h) a))
        c (f (+ t (* 0.5 h)) (scaled-add y (* 0.5 h) b))
        d (f (+ t h) (scaled-add y h c))]
    (scaled-add y (/ h 6.0) (mapv #(+ %1 (* 2 %2) (* 2 %3) %4) a b c d))))

(defn trajectory
  "从 y0 开始逐步积分, 包含起点, 可在 REPL 中用 take 限定长度."
  [f h y0]
  (map second (iterate (fn [[t y]] [(+ t h) (rk4 f h t y)]) [0.0 y0])))

(defn double-rate
  "两角由向下的竖直方向独立量起. 给出双摆的四维状态导数."
  [_ [a b u v]]
  (let [s (Math/sin (- a b)) c (Math/cos (- a b))
        x (- (* -19.6 (Math/sin a)) (* s v v))
        y (+ (* -9.8 (Math/sin b)) (* s u u))
        det (- 2 (sq c))]
    [u v (/ (- x (* c y)) det) (/ (- (* 2 y) (* c x)) det)]))

(defn double-energy
  "计算以双摆最低构型为势能零点时的能量."
  [[a b u v]]
  (+ (sq u) (* 0.5 v v) (* u v (Math/cos (- a b)))
     (* 9.8 (- 3 (* 2 (Math/cos a)) (Math/cos b)))))

(defn rigid-rate
  "主惯量为 1, 1.6, 2.2 的自由刚体. 状态为体角速度和单位四元数."
  [_ [a b c w x y z]]
  [(* -0.6 b c) (/ (* 1.2 c a) 1.6) (/ (* -0.6 a b) 2.2)
   (* -0.5 (+ (* x a) (* y b) (* z c)))
   (* 0.5 (- (+ (* w a) (* y c)) (* z b)))
   (* 0.5 (- (+ (* w b) (* z a)) (* x c)))
   (* 0.5 (- (+ (* w c) (* x b)) (* y a)))])

(defn rigid-invariants
  "返回动能、角动量平方与姿态四元数模长平方."
  [[a b c & q]]
  [(* 0.5 (+ (sq a) (* 1.6 b b) (* 2.2 c c)))
   (+ (sq a) (sq (* 1.6 b)) (sq (* 2.2 c)))
   (reduce + (map sq q))])

(defn standard-map
  "正弦冲量后的自由漂移. 保留展开角以便估计转数."
  [k [q p]]
  (let [p1 (+ p (* k (Math/sin q)))] [(+ q p1) p1]))

(defn inverse-map
  "先逆漂移, 后撤销冲量."
  [k [q p]]
  (let [q0 (- q p)] [q0 (- p (* k (Math/sin q0)))]))

(defn symplectic-grid
  "由生成函数构造缩放和剪切的复合, a 不为零."
  [a b [q p]]
  {:pre [(not (zero? a))]}
  [(* a q) (+ (/ p a) (* b q))])

(defn verlet
  "谐振子的对称冲量-漂移-冲量分裂."
  [h [q p]]
  (let [v (- p (* h 0.5 q)) x (+ q (* h v))]
    [x (- v (* 0.5 h x))]))

(defn driven-rate
  "快速振动支座的摆方程, 时间按自然频率归一化."
  [amplitude omega]
  (fn [t [q p]]
    [p (* -1 (+ 1 (* amplitude (sq omega) (Math/cos (* omega t)))) (Math/sin q))]))

(defn henon-energy
  "Hénon-Heiles 系统的总能量."
  [[x y p v]]
  (+ (* 0.5 (+ (sq x) (sq y) (sq p) (sq v))) (* x x y) (/ (* -1.0 y y y) 3)))

(defn henon-rate
  "Hénon-Heiles 四维向量场."
  [_ [x y p v]]
  [p v (* -1.0 x (+ 1 (* 2 y))) (- (sq y) y (sq x))])

(defn section
  "取连续状态中 x 正向过零处的 (y,py), 以线性插值定位."
  [states]
  (keep (fn [[[x y _ v] [x1 y1 _ v1]]]
          (when (and (neg? x) (>= x1 0))
            (let [r (/ x (- x x1))]
              [(+ y (* r (- y1 y))) (+ v (* r (- v1 v)))])))
        (partition 2 1 states)))
