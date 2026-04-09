curl -X POST http://127.0.0.1:20003/api/users \
-H "Content-Type: application/json" \
-d '{"name":"王五","age":30,"email":"wangwu@example.com"}'

curl http://127.0.0.1:20003/api/users

curl http://127.0.0.1:20003/api/users/1

curl -X PUT http://127.0.0.1:20003/api/users/1 \
-H "Content-Type: application/json" \
-d '{"name":"张三-已修改2","age":25,"email":"zhangsan-updated@example.com"}'

curl -X DELETE http://127.0.0.1:20003/api/users/1