@echo off
echo ============================================
echo 招聘系统性能测试 - 稳定性测试(72小时)
echo ============================================
echo.

:: 检查JMeter是否安装
where jmeter >nul 2>&1
if %errorlevel% neq 0 (
    echo 错误: JMeter 5.6.3 未安装或未配置到环境变量中
    echo 请先安装 JMeter 5.6.3 并配置环境变量
    pause
    exit /b 1
)

:: 创建测试结果目录
mkdir test_results 2>nul

:: 运行稳定性测试（后台运行）
echo 正在启动稳定性测试...
echo 测试计划: recruitment_performance_test.jmx
echo 测试时长: 72小时
echo 结果文件: test_results/stability_test.jtl
echo.

start /B jmeter -n -t recruitment_performance_test.jmx -l test_results/stability_test.jtl

echo ============================================
echo 稳定性测试已启动（后台运行）
echo 测试将持续72小时，请保持终端运行
echo 结果文件: test_results/stability_test.jtl
echo ============================================
pause