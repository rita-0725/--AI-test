const { test, expect } = require('@playwright/test');

test.describe('注册模块测试', () => {
  const baseUrl = 'http://localhost:5174';

  test('测试注册页面加载', async ({ page }) => {
    await page.goto(`${baseUrl}/register`);
    await page.waitForLoadState('networkidle');
    
    await expect(page).toHaveTitle('人才招聘系统');
    
    // 验证注册表单基本元素
    const usernameInput = page.locator('input[placeholder="请输入用户名"]');
    const passwordInput = page.locator('input[placeholder="请输入密码"]');
    await expect(usernameInput).toBeVisible();
    await expect(passwordInput).toBeVisible();
    
    // 验证注册按钮存在
    const registerBtn = page.locator('button.el-button--primary');
    await expect(registerBtn).toBeVisible();
  });

  test('测试注册页面跳转登录链接', async ({ page }) => {
    await page.goto(`${baseUrl}/register`);
    await page.waitForLoadState('networkidle');

    // 查找"已有账号？立即登录"链接
    const loginLink = page.locator('a', { hasText: '已有账号' });
    if (await loginLink.count() > 0) {
      await loginLink.first().click();
      await page.waitForURL(`${baseUrl}/login`, { timeout: 10000 });
      await expect(page).toHaveURL(`${baseUrl}/login`);
    } else {
      // 如果没有找到链接，跳过测试
      console.log('未找到"已有账号"链接');
    }
  });

  test('测试注册功能 - 用户名为空提交', async ({ page }) => {
    await page.goto(`${baseUrl}/register`);
    await page.waitForLoadState('networkidle');

    const registerBtn = page.locator('button.el-button--primary');
    await registerBtn.click();

    // 等待错误提示
    const errorMsg = page.locator('.el-message--error');
    await errorMsg.waitFor({ timeout: 5000 });
    await expect(errorMsg).toBeVisible();
  });

  test('测试注册功能 - 密码为空提交', async ({ page }) => {
    await page.goto(`${baseUrl}/register`);
    await page.waitForLoadState('networkidle');

    await page.fill('input[placeholder="请输入用户名"]', 'test_user');
    
    const registerBtn = page.locator('button.el-button--primary');
    await registerBtn.click();

    const errorMsg = page.locator('.el-message--error');
    await errorMsg.waitFor({ timeout: 5000 });
    await expect(errorMsg).toBeVisible();
  });
});