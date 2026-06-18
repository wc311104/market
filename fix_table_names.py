import os
import re

entity_dir = r'd:\程序问题解答\工程化项目训练\ai智能商城\backend\src\main\java\com\example\mall\entity'

table_name_mapping = {
    't_user': 'sys_user',
    't_goods': 'product',
    't_order': 'orders',
    't_category': 'product_category',
    't_goods_sku': 'product_sku',
    't_product': 'product',
    't_product_sku': 'product_sku',
    't_shopping_cart': 'shopping_cart',
    't_user_address': 'user_address',
    't_orders': 'orders',
    't_order_item': 'order_item',
    't_order_aftersale': 'order_aftersale',
    't_coupon': 'coupon',
    't_user_coupon': 'user_coupon',
    't_product_category': 'product_category',
    't_product_comment': 'product_comment',
    't_product_favorite': 'product_favorite',
    't_ai_conversation': 'ai_conversation',
    't_ai_message': 'ai_message',
    't_chat_message': 'chat_message',
    't_sys_log': 'sys_log',
    't_sys_role': 'sys_role',
    't_sys_permission': 'sys_permission',
    't_sys_role_permission': 'sys_role_permission',
}

for filename in os.listdir(entity_dir):
    if filename.endswith('.java'):
        filepath = os.path.join(entity_dir, filename)
        with open(filepath, 'r', encoding='utf-8') as f:
            content = f.read()
        
        modified = False
        for old_name, new_name in table_name_mapping.items():
            pattern = f'@TableName\\("{old_name}"\\)'
            replacement = f'@TableName("{new_name}")'
            if re.search(pattern, content):
                content = re.sub(pattern, replacement, content)
                modified = True
                print(f'✓ {filename}: {old_name} -> {new_name}')
        
        if modified:
            with open(filepath, 'w', encoding='utf-8') as f:
                f.write(content)

print('\n表名修复完成！')
