const { test, expect } = require('@playwright/test');

test.describe('基础功能测试', () => {
  const baseUrl = 'http://localhost:5174';

  test('测试登录页面加载', async ({ page }) => {
    await page.goto(`${baseUrl}/login`);
    await page.waitForLoadState('networkidle');
    
    await expect(page).toHaveTitle('人才招聘系统');
    const usernameInput = page.locator('input[placeholder="请输入用户名"]');
    const passwordInput = page.locator('input[placeholder="请输入密码"]');
    const loginBtn = page.locator('button.el-button--primary');
    
    await expect(usernameInput).toBeVisible();
    await expect(passwordInput).toBeVisible();
    await expect(loginBtn).toBeVisible();
  });

  test('测试登录功能 - 用户名错误', async ({ page }) => {
    await page.goto(`${baseUrl}/login`);
    await page.waitForLoadState('networkidle');

    await page.fill('input[placeholder="请输入用户名"]', 'wrong_user');
    await page.fill('input[placeholder="请输入密码"]', '123456');

    const loginBtn = page.locator('button.el-button--primary');
    await loginBtn.click();

    await page.waitForSelector('.el-message--error', { timeout: 5000 });
    await expect(page.locator('.el-message--error')).toBeVisible();
  });

  test('测试登录功能 - 密码错误', async ({ page }) => {
    await page.goto(`${baseUrl}/login`);
    await page.waitForLoadState('networkidle');

    await page.fill('input[placeholder="请输入用户名"]', 'test_apply_user');
    await page.fill('input[placeholder="请输入密码"]', 'wrong_password');

    const loginBtn = page.locator('button.el-button--primary');
    await loginBtn.click();

    await page.waitForSelector('.el-message--error', { timeout: 5000 });
    await expect(page.locator('.el-message--error')).toBeVisible();
  });

  test('测试登录功能 - 正确凭证', async ({ page }) => {
    // 在页面加载前就注册监听器
    let loginResponse = null;
    
    // 监听所有响应
    page.on('response', async response => {
      const url = response.url();
      // 检查是否是登录相关的请求
      if (url.includes('/api/auth/') || url.includes('/login')) {
        try {
          const json = await response.json();
          if (json.token && json.username) {
            loginResponse = json;
          }
        } catch (e) {
          // 不是JSON响应，忽略
        }
      }
    });

    await page.goto(`${baseUrl}/login`);
    await page.waitForLoadState('networkidle');

    await page.fill('input[placeholder="请输入用户名"]', 'test_apply_user');
    await page.fill('input[placeholder="请输入密码"]', '123456');

    const loginBtn = page.locator('button.el-button--primary');
    await loginBtn.click();

    // 等待页面跳转（单页应用）
    await page.waitForURL(`${baseUrl}/`, { timeout: 10000 });
    
    // 验证页面URL
    expect(page.url()).toBe(`${baseUrl}/`);
    
    // 验证登录成功（通过URL判断即可，因为已经跳转到首页）
    // 如果需要验证响应，可以检查localStorage中的token
    const token = await page.evaluate(() => localStorage.getItem('token'));
    expect(token).not.toBeNull();
  });

  test('测试注册页面加载', async ({ page }) => {
    await page.goto(`${baseUrl}/register`);
    await page.waitForLoadState('networkidle');
    
    await expect(page).toHaveTitle('人才招聘系统');
    const usernameInput = page.locator('input[placeholder="请输入用户名"]');
    const passwordInput = page.locator('input[placeholder="请输入密码"]');
    
    await expect(usernameInput).toBeVisible();
    await expect(passwordInput).toBeVisible();
  });

  test('测试职位页面加载', async ({ page }) => {
    await page.goto(`${baseUrl}/jobs`);
    await page.waitForLoadState('networkidle');
    
    await expect(page).toHaveTitle('人才招聘系统');
  });

  test('测试未登录时申请职位跳转登录', async ({ page }) => {
    await page.goto(`${baseUrl}/jobs/1`);
    await page.waitForLoadState('networkidle');

    const applyBtn = page.locator('button', { hasText: '登录后申请' });
    if (await applyBtn.count() > 0) {
      await applyBtn.click();
      await page.waitForURL(`${baseUrl}/login`, { timeout: 10000 });
      await expect(page).toHaveURL(`${baseUrl}/login`);
    }
  });
});