@echo off
echo ============================================
echo 招聘系统性能测试 - 负载测试
echo ============================================
echo.

:: 直接指定JMeter路径
set JMETER_PATH=D:\apache-jmeter-5.6.3\bin\jmeter.bat

:: 检查JMeter是否存在
if not exist %JMETER_PATH% (
    echo 错误: JMeter 未找到
    echo 路径: %JMETER_PATH%
    echo.
    echo 请确认JMeter安装路径是否正确
    pause
    exit /b 1
)

:: 创建测试结果目录（强制创建）
if not exist "test_results" (
    echo 创建测试结果目录...
    mkdir test_results
)

:: 删除旧报告目录（如果存在）
if exist "test_results\load_test_report" (
    echo 删除旧报告目录...
    rmdir /s /q "test_results\load_test_report"
)

:: 运行负载测试
echo 正在启动负载测试...
echo JMeter路径: %JMETER_PATH%
echo 测试计划: recruitment_performance_test.jmx
echo 结果文件: test_results/load_test.jtl
echo.

"%JMETER_PATH%" -n -t recruitment_performance_test.jmx -l test_results/load_test.jtl -e -o test_results/load_test_report

echo.
echo ============================================
echo 负载测试完成！
echo 报告位置: test_results/load_test_report/index.html
echo ============================================
pause