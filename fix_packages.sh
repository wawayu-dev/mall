#!/bin/bash
PROJECT_ROOT="/Users/miaomiaomiao/Code/java/mall-server"
cd $PROJECT_ROOT

# Fix packages in entities
for f in mall-dao/src/main/java/com/mimile/mall/entity/*/*.java; do
  [ -f "$f" ] || continue
  dir=$(basename $(dirname $f))
  sed -i '' "s/package com.mimile.mall.entity;/package com.mimile.mall.entity.$dir;/" $f
done

# Fix packages in mappers
for f in mall-dao/src/main/java/com/mimile/mall/mapper/*/*.java; do
  [ -f "$f" ] || continue
  dir=$(basename $(dirname $f))
  sed -i '' "s/package com.mimile.mall.mapper;/package com.mimile.mall.mapper.$dir;/" $f
done

# Fix packages in services
for f in mall-core/src/main/java/com/mimile/mall/service/*/*.java; do
  [ -f "$f" ] || continue
  dir=$(basename $(dirname $f))
  sed -i '' "s/package com.mimile.mall.service;/package com.mimile.mall.service.$dir;/" $f
done

# Fix packages in service impls
for f in mall-core/src/main/java/com/mimile/mall/service/impl/*/*.java; do
  [ -f "$f" ] || continue
  dir=$(basename $(dirname $f))
  sed -i '' "s/package com.mimile.mall.service.impl;/package com.mimile.mall.service.impl.$dir;/" $f
done

# Fix packages in API controllers
for f in mall-api/src/main/java/com/mimile/mall/controller/*/*.java; do
  [ -f "$f" ] || continue
  dir=$(basename $(dirname $f))
  sed -i '' "s/package com.mimile.mall.controller;/package com.mimile.mall.controller.$dir;/" $f
done

# Fix packages in API tests
for f in mall-api/src/test/java/com/mimile/mall/controller/*/*.java; do
  [ -f "$f" ] || continue
  dir=$(basename $(dirname $f))
  sed -i '' "s/package com.mimile.mall.controller;/package com.mimile.mall.controller.$dir;/" $f
done

# Fix imports globally
find . -name "*.java" -type f | while read f; do
  sed -i '' 's/import com.mimile.mall.entity.Ums/import com.mimile.mall.entity.member.Ums/g' "$f"
  sed -i '' 's/import com.mimile.mall.entity.Pms/import com.mimile.mall.entity.product.Pms/g' "$f"
  sed -i '' 's/import com.mimile.mall.entity.Oms/import com.mimile.mall.entity.order.Oms/g' "$f"
  sed -i '' 's/import com.mimile.mall.entity.Sms/import com.mimile.mall.entity.marketing.Sms/g' "$f"

  sed -i '' 's/import com.mimile.mall.mapper.Ums/import com.mimile.mall.mapper.member.Ums/g' "$f"
  sed -i '' 's/import com.mimile.mall.mapper.Pms/import com.mimile.mall.mapper.product.Pms/g' "$f"
  sed -i '' 's/import com.mimile.mall.mapper.Oms/import com.mimile.mall.mapper.order.Oms/g' "$f"
  sed -i '' 's/import com.mimile.mall.mapper.Sms/import com.mimile.mall.mapper.marketing.Sms/g' "$f"

  sed -i '' 's/import com.mimile.mall.service.Ums/import com.mimile.mall.service.member.Ums/g' "$f"
  sed -i '' 's/import com.mimile.mall.service.Pms/import com.mimile.mall.service.product.Pms/g' "$f"
  sed -i '' 's/import com.mimile.mall.service.Oms/import com.mimile.mall.service.order.Oms/g' "$f"
  sed -i '' 's/import com.mimile.mall.service.Sms/import com.mimile.mall.service.marketing.Sms/g' "$f"
  
  sed -i '' 's/import com.mimile.mall.controller.Ums/import com.mimile.mall.controller.member.Ums/g' "$f"
  sed -i '' 's/import com.mimile.mall.controller.Pms/import com.mimile.mall.controller.product.Pms/g' "$f"
  sed -i '' 's/import com.mimile.mall.controller.Oms/import com.mimile.mall.controller.order.Oms/g' "$f"
  sed -i '' 's/import com.mimile.mall.controller.Sms/import com.mimile.mall.controller.marketing.Sms/g' "$f"
done