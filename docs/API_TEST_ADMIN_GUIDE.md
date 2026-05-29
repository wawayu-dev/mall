## 8. 后台管理接口 (Admin)

### 8.1 会员信息与财务管理 (AdminMemberController)
- **获取会员列表**: `GET /admin/member/list` (可传 `keyword`, `pageNum`, `pageSize`)
- **修改会员余额**: `POST /admin/member/updateBalance/{id}` (需传 `amount`, `note`)
- **修改会员积分**: `POST /admin/member/updateIntegration/{id}` (需传 `amount`, `note`)
- **获取余额记录**: `GET /admin/member/balanceLog/{id}`
- **获取积分记录**: `GET /admin/member/integrationLog/{id}`

### 8.2 第三方店铺管理 (AdminShopController)
- **获取店铺列表**: `GET /admin/shop/list` (可传 `keyword`, `status`)
- **审核修改店铺状态**: `POST /admin/shop/updateStatus/{id}` (需传 `status`)

### 8.3 资产管理 - 优惠券与礼品卡 (AdminAssetController)
- **获取优惠券列表**: `GET /admin/asset/coupon/list`
- **创建优惠券**: `POST /admin/asset/coupon/create`
- **修改优惠券**: `POST /admin/asset/coupon/update/{id}`
- **删除优惠券**: `POST /admin/asset/coupon/delete/{id}`
- **获取礼品卡列表**: `GET /admin/asset/giftCard/list`
- **创建礼品卡**: `POST /admin/asset/giftCard/create`
- **删除礼品卡**: `POST /admin/asset/giftCard/delete/{id}`

### 8.4 互动管理 - 站内信与评论审核 (AdminInteractionController)
- **发送站内信**: `POST /admin/interaction/message/send` (Body 传 `title`, `content`, `memberId`)
- **获取评论列表**: `GET /admin/interaction/comment/list`
- **审核评论(显示/隐藏)**: `POST /admin/interaction/comment/updateStatus/{id}` (需传 `showStatus`)
- **删除评论**: `POST /admin/interaction/comment/delete/{id}`

### 8.5 商品分类管理 (AdminProductCategoryController)
- **获取商品分类树形结构**: `GET /admin/productCategory/treeList`
- **分页获取分类列表**: `GET /admin/productCategory/list/{parentId}` (可传 `pageNum`, `pageSize`)
- **创建商品分类**: `POST /admin/productCategory/create`
- **修改商品分类**: `POST /admin/productCategory/update/{id}`
- **删除商品分类**: `POST /admin/productCategory/delete/{id}`

### 8.6 商品管理 (AdminProductController)
- **获取商品列表**: `GET /admin/product/list` (可传 `keyword`, `categoryId`, `publishStatus`, `newStatus`, `recommandStatus`, `pageNum`, `pageSize`)
- **创建商品**: `POST /admin/product/create`
- **修改商品**: `POST /admin/product/update/{id}`
- **删除商品**: `POST /admin/product/delete/{id}`
- **批量上下架**: `POST /admin/product/update/publishStatus` (需传 `ids`, `publishStatus`)
- **批量设为新品**: `POST /admin/product/update/newStatus` (需传 `ids`, `newStatus`)
- **批量设为推荐(特卖/热卖)**: `POST /admin/product/update/recommandStatus` (需传 `ids`, `recommandStatus`)

### 8.7 促销活动管理 (AdminPromotionController)
- **获取秒杀活动列表**: `GET /admin/promotion/flash/list`
- **获取团购活动列表**: `GET /admin/promotion/group/list`
- **获取组合套餐列表**: `GET /admin/promotion/combo/list`

### 8.8 订单与物流管理 (AdminOrderController)
- **获取订单列表**: `GET /admin/order/list`
- **订单发货**: `POST /admin/order/deliver`
- **退款与售后处理**: `POST /admin/order/refund`

### 8.9 游戏与专区管理 (AdminGameController)
- **获取积分商城商品**: `GET /admin/game/pointsMall/list`
- **获取小游戏配置**: `GET /admin/game/config/list`
- **获取抽奖记录**: `GET /admin/game/record/list`
