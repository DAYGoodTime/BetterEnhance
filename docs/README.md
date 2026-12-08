# BGTE 文档索引

**仅在当前任务确实需要时，才打开相关文档或章节。** 本页用于定位，不是必读清单；不要默认逐篇读取或扫读整个 `docs/`。迁入的旧项目文档仅供参考，不代表当前已实现功能。

## 当前项目与开发指南

- [当前项目知识库](wiki/development/项目知识库.md)
  - [TST 可选加载、机器及配方注册](wiki/development/项目知识库.md#初始化与注册)
  - [TST 0.8.2 开发依赖与 SRG → MCP 转换排障](wiki/development/项目知识库.md#技术与依赖)
  - [蒸汽工业电解机与 Markdown Tooltip](wiki/development/项目知识库.md#蒸汽工业电解机)
  - [单元毁灭者电解机与真实多流体输出](wiki/development/项目知识库.md#单元毁灭者电解机)
  - [单元毁灭者搅拌机：蒸汽至 EV 与真实多流体输入／输出](wiki/development/项目知识库.md#单元毁灭者搅拌机)
  - [ME 输出总成：界面、WAILA、容量继承、升级配方、蒸汽机识别与 Mixin 兼容边界](wiki/development/项目知识库.md#me输出总成)
- [Gradle 开发指南](wiki/development/Gradle开发指南.md)（含 [GT 中文资源缺失排障](wiki/development/Gradle开发指南.md#排障要点)）
- [Mixin 开发指南](wiki/development/Mixin开发指南.md)
- [机器 Tooltip 编写规范](wiki/development/机器Tooltip编写规范.md)
- [项目开发约束（AGENTS.md）](../AGENTS.md)

## 第三方参考

不应随意新增 GTNL 知识、研究笔记或参考资料，也不要每实现一个特性就在参考资料中追加引用。开发时按需查阅参考代码即可；只有用户明确要求，或确有需要长期保留、可复用的知识时，才补充相关文档。不要自动把本次检索路径、API 核对过程和实现经过写入知识库或参考索引。

- [第三方参考总索引](wiki/references/README.md)
- [GT-Not-Leisure 本地代码参考索引](wiki/references/GT-Not-Leisure参考索引.md)：[长整型输入消耗](wiki/references/GT-Not-Leisure参考索引.md#长整型输入消耗)、[GT 原生长整型并行产出与拆栈](wiki/references/GT-Not-Leisure参考索引.md#长整型并行产出)
- [GTNL 多方块组织与多批燃料](wiki/references/GTNL多方块组织与多批燃料.md)
- [GT5U 框架笔记](wiki/references/GT5U框架笔记.md)：[BGTE 配方材料获取约定](wiki/references/GT5U框架笔记.md#bgte-配方材料获取约定gt5u-50954265-核对)
- [TST 本地与远程参考索引](wiki/references/TST参考索引.md)
- [TST 大型机器分片总结](wiki/references/TST大型机器分片总结.md)
- [MessTech 知识笔记](wiki/references/MessTech知识笔记.md)
- [IC2 2.2.828 反应堆燃料棒公式](wiki/references/IC2-2.2.828反应堆燃料棒公式.md)
- [Mekanism 裂变反应堆发热与冷却剂公式](wiki/references/Mekanism裂变反应堆发热与冷却剂公式.md)
- [第三方来源与许可](../THIRD_PARTY_NOTICES.md)

## 设计草稿

- [设计草稿索引](draft/README.md)
- [地狱接口设计草稿](draft/blocks/地狱接口.md)

## 维护与历史

正式正文只保留当前事实与约定，早期设计写入 `draft/`，新增文档时将其加入本索引。

**只有用户明确提出维护记录时，才创建、追加或修改开发验证记录和文档修订记录。** 日常开发、验证或文档修改不自动补记。用户要求补记时，原则上只在末尾追加简洁条目，不改写或重排历史。

- [开发验证记录](开发验证记录.md)：交付、命令与验证结果。
- [文档修订记录](文档修订记录.md)：文档修订事项。
- [归档：TST 注册说明旧文](wiki/archive/development/2026-11-02-TST注册说明旧文.md)

历史记录和归档仅在确需追溯或排障时读取；历史验证成功不代表当前工作区已验收。
