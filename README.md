# 基于SpringBoot+Vue的网上订餐系统设计与实现

**项目编号** `A-187`  
**技术栈** SpringBoot / Vue

需要源码、SQL 或配套资料，请通过[领取说明](https://github.com/shiyecoder/project-showcase/blob/main/GET-PROJECT.md)里的微信或抖音联系，发送「领取项目 A-187，基于SpringBoot+Vue的网上订餐系统设计与实现」。具体材料以回复为准。

## 项目简介

本系统是一套基于B/S架构的网上订餐系统，覆盖用户（顾客）、商家、管理员三种角色，采用前后端分离架构，前端使用Vue3 + Element Plus，后端使用Spring Boot + MyBatis，数据库使用MySQL。

为管理员提供订单、菜品、角色、收货地址、Announcements、认证等后台管理能力，保证基础数据可维护、业务记录可追溯。

#### 适用角色

- **管理员(admin)**　系统管理者，负责用户管理、商家审核、公告发布、数据监控、投诉处理、角色权限管理。
- **商家(merchant)**　餐饮商家，负责店铺管理、菜品管理、订单处理、数据统计、评价回复。
- **用户(user)**　普通消费者，负责浏览菜品、购物车操作、下单支付、评价投诉、个人中心。

#### 核心功能

**登录注册**

- **用户注册**　用户名、密码、昵称、手机号。
- **商家注册**　用户名、密码、店铺名称、联系电话、地址。
- **登录**　用户名+密码登录，支持三种角色登录。

**个人信息管理**

修改个人信息（昵称、手机号、邮箱、性别）。上传/修改头像（头像同步显示在右上角）。

菜单根据角色权限动态获取。

- **用户列表（分页、搜索**　用户名/手机号/状态）。

- **商家列表（分页、搜索**　店铺名称/状态）。

- **订单列表（分页、搜索**　订单号/用户/商家/状态）。

**菜品管理**

- **菜品列表（分页、搜索**　菜品名称/商家/分类/状态）。
- **菜品列表（分页、搜索**　名称/分类/状态）。
- 新增菜品（名称、分类、价格、原价、图片上传、描述）。

- **公告列表（分页、搜索**　标题/类型/状态）。

**评价管理**

- **评价列表（分页、搜索**　用户/商家/评分）。
- 对已完成订单进行评价（评分+文字+图片上传）。

- **投诉列表（分页、搜索**　类型/状态）。

查看/编辑店铺信息（名称、logo、简介、地址、营业时间、起送价、配送费）。

提交投诉（类型+内容+图片上传）。

- **界面采用经典后台三栏结构**　顶部栏（系统名称 + 当前用户 + 退出） + 左侧菜单（按模块折叠） + 右侧内容区（路由视图）。菜单项与路由表一一对应，登录后按角色加载。

- **展示列**　订单编号，唯一 / 下单用户ID / 商家ID / 收货地址ID / 商品总金额 / 配送费 / 实际支付金额（总金额+配送费） / 订单状态: 0-待支付 1-已支付待接单 2-已接单 3-配送中 4-已完成 5-已取消 6-已退款。

**界面设计原则**

- **布局**　管理端固定侧边栏 + 自适应内容区。小程序单列纵向滚动，底部 tabBar 不超过 5 项。
- **适配**　管理端最小宽度 1280px。小程序适配 iPhone 与主流安卓机型安全区。

该模块的接口由框架路由直接映射到处理函数，核心逻辑集中在服务端对数据表的读写与参数校验上。请求参数与返回结构遵循第 2 章 3.4 节的统一约定。

- **越权防护**　查询与修改操作均带当前登录用户 ID 作为条件，防止通过改 URL 参数访问他人数据。

- **静态资源**　图片统一存放于 uploads / static 目录，由服务端直接返回，避免重复读写数据库。

#### 系统设计

请求自上而下穿过各层，返回值再自下而上封装。跨域、登录态校验等横切逻辑放在拦截器 / 中间件中统一处理，避免在每个接口里重复编写。

## 界面截图

[![演示视频 00:10](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-187/01.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-187/01.jpg)
[![演示视频 00:15](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-187/02.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-187/02.jpg)

[![演示视频 00:33](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-187/03.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-187/03.jpg)
[![演示视频 00:51](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-187/04.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-187/04.jpg)

[![演示视频 01:12](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-187/05.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-187/05.jpg)
[![演示视频 01:30](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-187/06.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-187/06.jpg)

[![演示视频 01:48](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-187/07.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-187/07.jpg)
[![演示视频 02:06](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-187/08.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-187/08.jpg)

[![系统首页](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-187/09.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-187/09.jpg)
[![后台工作台](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-187/10.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-187/10.jpg)

图片来自演示视频截帧、项目文档中的界面图。

### 演示视频

原项目包含演示视频。联系时发送「领取项目 A-187」，可一并询问对应视频。

[返回项目总目录](https://github.com/shiyecoder/project-showcase)
