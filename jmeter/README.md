# 招聘系统 JMeter 性能测试方案

## 测试环境要求

- JMeter 5.6.3
- Java 8+
- 后端服务运行在 http://localhost:8080

## 文件结构

```
jmeter/
├── recruitment_performance_test.jmx  # JMeter测试计划
├── test_data/
│   ├── users.csv                    # 用户登录数据
│   └── search_params.csv            # 职位搜索参数
├── run_load_test.bat                # 负载测试脚本
├── run_stability_test.bat           # 稳定性测试脚本
└── README.md                        # 说明文档
```

## 测试场景

### 1. 用户并发登录测试
- 并发用户数：100
- 启动时间：10秒
- 验证认证接口的并发处理能力

### 2. 职位搜索并发查询
- 并发用户数：200
- 启动时间：20秒
- 循环次数：10
- 验证查询接口响应速度

### 3. 职位申请并发提交
- 并发用户数：50
- 启动时间：5秒
- 循环次数：5
- 验证数据写入的并发安全性

### 4. 稳定性测试（72小时）
- 并发用户数：50
- 启动时间：60秒
- 持续时长：72小时（259200秒）
- 验证内存泄漏、服务稳定性

## 运行测试

### 负载测试
```bash
run_load_test.bat
```

### 稳定性测试
```bash
run_stability_test.bat
```

### 手动运行
```bash
# 负载测试
jmeter -n -t recruitment_performance_test.jmx -l test_results/load_test.jtl -e -o test_results/load_test_report

# 稳定性测试
jmeter -n -t recruitment_performance_test.jmx -l test_results/stability_test.jtl
```

## 测试指标阈值

| 指标 | 阈值 |
|-----|-----|
| 平均响应时间 | < 500ms |
| 最大响应时间 | < 2000ms |
| 95%响应时间 | < 1000ms |
| 错误率 | < 1% |
| 吞吐量 | > 1000 req/s |

## 注意事项

1. 确保后端服务已启动并运行在 http://localhost:8080
2. 确保数据库中已有测试数据（用户、职位、简历）
3. JWT Token有效期需足够长（当前配置为24小时）
4. 稳定性测试需保持终端持续运行
5. 建议配合服务器监控工具（如Prometheus+Grafana）