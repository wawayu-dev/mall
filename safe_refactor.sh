#!/bin/bash

# Move entities
cd mall-dao/src/main/java/com/mimile/mall/entity
mkdir -p member product order marketing
mv Ums*.java member/ 2>/dev/null
mv Pms*.java product/ 2>/dev/null
mv Oms*.java order/ 2>/dev/null
mv Sms*.java marketing/ 2>/dev/null
cd - > /dev/null

# Move mappers
cd mall-dao/src/main/java/com/mimile/mall/mapper
mkdir -p member product order marketing
mv Ums*.java member/ 2>/dev/null
mv Pms*.java product/ 2>/dev/null
mv Oms*.java order/ 2>/dev/null
mv Sms*.java marketing/ 2>/dev/null
cd - > /dev/null

# Move services
cd mall-core/src/main/java/com/mimile/mall/service
mkdir -p member product order marketing
mv Ums*.java member/ 2>/dev/null
mv Pms*.java product/ 2>/dev/null
mv Oms*.java order/ 2>/dev/null
mv Sms*.java marketing/ 2>/dev/null

# Move service impls
cd impl
mkdir -p member product order marketing
mv Ums*.java member/ 2>/dev/null
mv Pms*.java product/ 2>/dev/null
mv Oms*.java order/ 2>/dev/null
mv Sms*.java marketing/ 2>/dev/null
cd - > /dev/null
cd - > /dev/null

# Move controllers
cd mall-api/src/main/java/com/mimile/mall/controller
mkdir -p member product order marketing
mv Ums*.java member/ 2>/dev/null
mv Pms*.java product/ 2>/dev/null
mv Oms*.java order/ 2>/dev/null
mv Sms*.java marketing/ 2>/dev/null
cd - > /dev/null

# Move controller tests
cd mall-api/src/test/java/com/mimile/mall/controller
mkdir -p member product order marketing
mv Ums*.java member/ 2>/dev/null
mv Pms*.java product/ 2>/dev/null
mv Oms*.java order/ 2>/dev/null
mv Sms*.java marketing/ 2>/dev/null
cd - > /dev/null

# Update packages
for f in mall-dao/src/main/java/com/mimile/mall/entity/*/*.java; do
  dir=$(basename $(dirname $f))
  sed -i '' "s/package com.mimile.mall.entity;/package com.mimile.mall.entity.$dir;/" $f
done

for f in mall-dao/src/main/java/com/mimile/mall/mapper/*/*.java; do
  dir=$(basename $(dirname $f))
  sed -i '' "s/package com.mimile.mall.mapper;/package com.mimile.mall.mapper.$dir;/" $f
done

for f in mall-core/src/main/java/com/mimile/mall/service/*/*.java; do
  dir=$(basename $(dirname $f))
  sed -i '' "s/package com.mimile.mall.service;/package com.mimile.mall.service.$dir;/" $f
done

for f in mall-core/src/main/java/com/mimile/mall/service/impl/*/*.java; do
  dir=$(basename $(dirname $f))
  sed -i '' "s/package com.mimile.mall.service.impl;/package com.mimile.mall.service.impl.$dir;/" $f
done

for f in mall-api/src/main/java/com/mimile/mall/controller/*/*.java; do
  dir=$(basename $(dirname $f))
  sed -i '' "s/package com.mimile.mall.controller;/package com.mimile.mall.controller.$dir;/" $f
done

for f in mall-api/src/test/java/com/mimile/mall/controller/*/*.java; do
  dir=$(basename $(dirname $f))
  sed -i '' "s/package com.mimile.mall.controller;/package com.mimile.mall.controller.$dir;/" $f
done

# Update imports globally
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
