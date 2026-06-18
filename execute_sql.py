import pymysql

db_config = {
    'host': 'localhost',
    'port': 3306,
    'user': 'root',
    'password': '311104',
    'database': 'ai_mall',
    'charset': 'utf8mb4'
}

sql_file = r'd:\程序问题解答\工程化项目训练\ai智能商城\add_deleted_field.sql'

conn = pymysql.connect(**db_config)
cursor = conn.cursor()

with open(sql_file, 'r', encoding='utf-8') as f:
    sql_content = f.read()

sql_statements = [line.strip() for line in sql_content.split(';') if line.strip() and not line.strip().startswith('--')]

for sql in sql_statements:
    try:
        cursor.execute(sql)
        print(f"✓ 执行成功: {sql[:60]}...")
    except Exception as e:
        if "Duplicate column name" in str(e):
            print(f"⊘ 字段已存在: {sql[:60]}...")
        else:
            print(f"✗ 执行失败: {sql[:60]}...")
            print(f"  错误: {e}")

conn.commit()
cursor.close()
conn.close()
print("\n数据库字段添加完成！")
