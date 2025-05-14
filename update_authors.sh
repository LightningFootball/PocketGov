#!/bin/bash

# 查找所有包含'@author Zhongwei Zhang'但不包含'@u7873779'的Java文件
find ./app/src -type f -name "*.java" -exec grep -l "@author Zhongwei Zhang" {} \; | xargs -I{} sed -i '' 's/@author Zhongwei Zhang/@author Zhongwei Zhang @u7873779/g' {}

echo "作者信息已更新完成！" 