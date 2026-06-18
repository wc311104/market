import pymysql
import os
import re

db_config = {
    'host': 'localhost',
    'port': 3306,
    'user': 'root',
    'password': '311104',
    'database': 'ai_mall',
    'charset': 'utf8mb4'
}

entity_dir = r'd:\程序问题解答\工程化项目训练\ai智能商城\backend\src\main\java\com\example\mall\entity'

conn = pymysql.connect(**db_config)
cursor = conn.cursor()

cursor.execute("SHOW TABLES")
tables = [row[0] for row in cursor.fetchall()]
print(f"数据库中的表: {tables}\n")

table_columns = {}
for table in tables:
    cursor.execute(f"DESC `{table}`")
    columns = [row[0] for row in cursor.fetchall()]
    table_columns[table] = columns
    print(f"表 {table} 字段: {columns}")

print("\n" + "="*80 + "\n")

camel_to_snake_pattern = re.compile(r'(?<!^)(?=[A-Z])')

def camel_to_snake(name):
    return camel_to_snake_pattern.sub('_', name).lower()

for filename in os.listdir(entity_dir):
    if not filename.endswith('.java') or filename == 'BaseEntity.java':
        continue
    
    filepath = os.path.join(entity_dir, filename)
    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()
    
    table_name_match = re.search(r'@TableName\("([^"]+)"\)', content)
    if not table_name_match:
        continue
    
    table_name = table_name_match.group(1)
    if table_name not in table_columns:
        print(f"⚠️  表 {table_name} 在数据库中不存在，跳过 {filename}")
        continue
    
    db_columns = table_columns[table_name]
    
    field_pattern = r'@TableField\(.*?\)\s*\n\s*private\s+\w+\s+(\w+);|private\s+\w+\s+(\w+);'
    class_pattern = r'public\s+class\s+\w+\s+extends\s+BaseEntity\s*{'
    
    if not re.search(class_pattern, content):
        print(f"⚠️  {filename} 不继承 BaseEntity，跳过")
        continue
    
    base_fields = {'id', 'createTime', 'updateTime', 'deleted'}
    all_fields = base_fields.copy()
    
    for match in re.finditer(field_pattern, content):
        field_name = match.group(1) or match.group(2)
        if field_name and not field_name.startswith('serialVersionUID'):
            all_fields.add(field_name)
    
    missing_in_db = []
    for field in all_fields:
        column_name = camel_to_snake(field)
        if column_name not in db_columns:
            missing_in_db.append((field, column_name))
    
    if missing_in_db:
        print(f"✗ {filename} -> {table_name} 有 {len(missing_in_db)} 个字段在数据库中不存在:")
        for field, column in missing_in_db:
            print(f"   - {field} ({column})")
        
        for field, column in missing_in_db:
            add_sql = f"ALTER TABLE `{table_name}` ADD COLUMN `{column}` VARCHAR(255) DEFAULT NULL"
            try:
                cursor.execute(add_sql)
                print(f"   ✓ 已添加字段 {column}")
            except Exception as e:
                if "Duplicate column name" in str(e):
                    print(f"   ⊘ 字段 {column} 已存在")
                else:
                    print(f"   ✗ 添加失败: {e}")
        
        conn.commit()
        print()

cursor.close()
conn.close()
print("\n所有实体类字段检查完成！")
