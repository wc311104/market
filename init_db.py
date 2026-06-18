import pymysql
import os

db_config = {
    'host': 'localhost',
    'port': 3306,
    'user': 'root',
    'password': '311104',
    'database': 'ai_mall',
    'charset': 'utf8mb4'
}

def execute_sql_file(filepath):
    conn = pymysql.connect(**db_config)
    cursor = conn.cursor()
    
    with open(filepath, 'r', encoding='utf-8') as f:
        sql_content = f.read()
    
    sql_statements = []
    current_statement = []
    in_comment = False
    
    for line in sql_content.split('\n'):
        line_stripped = line.strip()
        
        if line_stripped.startswith('--') or line_stripped.startswith('/*'):
            continue
        if line_stripped.startswith('*/'):
            in_comment = False
            continue
        if in_comment:
            continue
        if '/*' in line_stripped and '*/' not in line_stripped:
            in_comment = True
            continue
            
        current_statement.append(line)
        
        if line_stripped.endswith(';'):
            full_statement = '\n'.join(current_statement)
            if full_statement.strip():
                sql_statements.append(full_statement)
            current_statement = []
    
    if current_statement:
        full_statement = '\n'.join(current_statement)
        if full_statement.strip():
            sql_statements.append(full_statement)
    
    for i, sql in enumerate(sql_statements, 1):
        try:
            cursor.execute(sql)
            print(f"✓ 执行第 {i} 条SQL成功")
        except Exception as e:
            print(f"✗ 执行第 {i} 条SQL失败: {e}")
            print(f"SQL: {sql[:200]}...")
    
    conn.commit()
    cursor.close()
    conn.close()
    print("\n数据库初始化完成！")

if __name__ == '__main__':
    schema_path = r'd:\程序问题解答\工程化项目训练\ai智能商城\sql\mall_schema.sql'
    data_path = r'd:\程序问题解答\工程化项目训练\ai智能商城\sql\mall_data.sql'
    
    print("=== 执行建表脚本 ===")
    execute_sql_file(schema_path)
    
    print("\n=== 执行数据初始化脚本 ===")
    execute_sql_file(data_path)
