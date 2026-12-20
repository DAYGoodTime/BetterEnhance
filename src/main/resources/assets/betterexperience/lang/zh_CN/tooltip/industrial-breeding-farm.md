用来模拟反复繁殖的劳作，可以自行繁殖种子，并且遵循原来的概率，必须使用强化铲子
需要放入已分析的种子，最多 {color_amount:{var:capacity}} 粒
每 {color_speed:{var:seconds} 秒}产出同属性种子，按原种的每 {color_amount:{var:resistance}} 点抗性产出一粒，余数按概率判定
等级玻璃每级使额外产出一粒种子的概率增加 {color_amount:{var:glassChance}} 个百分点，最高 {color_amount:100%}
{hr}
每轮每粒种子消耗 {color_efficiency:{var:powerPerSeed} EU/t}，和 {color_amount:{var:water} L} 水
种子总数超过 {color_amount:{var:normalThreshold}} 粒时，每粒额外消耗 {color_amount:{var:fertilizer} L} 流体肥料
种子总数超过 {color_amount:{var:enrichedThreshold}} 粒时，每粒额外消耗 {color_amount:{var:fertilizer} L} 富集肥料
{hr}
{color_mode:输入}：从普通输入总线装入种子及所需基座
{color_mode:工作}：繁殖种子
{color_mode:输出}：将存放的种子和基座送往输出总线
