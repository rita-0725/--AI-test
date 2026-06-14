const { test, expect } = require('@playwright/test');

test.describe('职位申请模块测试', () => {
  const baseUrl = 'http://localhost:5174';
  const testUsername = 'test_apply_user';
  const testPassword = '123456';

  async function login(page) {
    await page.goto(`${baseUrl}/login`);
    await page.waitForLoadState('networkidle');
    
    const loginBtn = page.locator('button.el-button--primary');
    await loginBtn.waitFor({ timeout: 10000 });
    
    await page.fill('input[placeholder="请输入用户名"]', testUsername);
    await page.fill('input[placeholder="请输入密码"]', testPassword);
    
    await loginBtn.click();
    await page.waitForURL(`${baseUrl}/`, { timeout: 15000 });
  }

  test('测试职位列表页面访问', async ({ page }) => {
    await page.goto(`${baseUrl}/jobs`);
    await page.waitForLoadState('networkidle');
    
    await expect(page).toHaveTitle('人才招聘系统');
  });

  test('测试职位详情页面访问', async ({ page }) => {
    await page.goto(`${baseUrl}/jobs/1`);
    await page.waitForLoadState('networkidle');
    
    await expect(page).toHaveTitle('人才招聘系统');
  });

  test('测试登录后访问职位列表', async ({ page }) => {
    await login(page);
    
    // 尝试访问职位列表
    await page.goto(`${baseUrl}/jobs`);
    await page.waitForLoadState('networkidle');
    
    await expect(page).toHaveURL(`${baseUrl}/jobs`);
    await expect(page).toHaveTitle('人才招聘系统');
  });

  test('测试登录后访问申请记录', async ({ page }) => {
    await login(page);
    
    await page.goto(`${baseUrl}/applications`);
    await page.waitForLoadState('networkidle');
    
    await expect(page).toHaveURL(`${baseUrl}/applications`);
    await expect(page).toHaveTitle('人才招聘系统');
  });

  test('测试未登录时申请职位跳转登录', async ({ page }) => {
    await page.goto(`${baseUrl}/jobs/1`);
    await page.waitForLoadState('networkidle');

    // 查找申请相关按钮
    const applyBtn = page.locator('button', { hasText: '申请' });
    if (await applyBtn.count() > 0) {
      await applyBtn.first().click();
      
      // 可能跳转到登录页或显示登录提示
      try {
        await page.waitForURL(`${baseUrl}/login`, { timeout: 5000 });
        await expect(page).toHaveURL(`${baseUrl}/login`);
      } catch (e) {
        // 如果没有跳转，检查是否有登录提示
        const loginPrompt = page.locator('text=登录');
        await expect(loginPrompt).toBeVisible();
      }
    }
  });
});