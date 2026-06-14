# Instructions

- Following Playwright test failed.
- Explain why, be concise, respect Playwright best practices.
- Provide a snippet of code with the fix, if possible.

# Test info

- Name: tests\register.spec.js >> 注册模块测试 >> 测试注册功能 - 用户名为空提交
- Location: tests\register.spec.js:39:3

# Error details

```
TimeoutError: locator.waitFor: Timeout 5000ms exceeded.
Call log:
  - waiting for locator('.el-message--error') to be visible

```

# Page snapshot

```yaml
- generic [ref=e3]:
  - generic [ref=e5]:
    - heading "人才招聘系统" [level=1] [ref=e6]
    - menubar [ref=e8]:
      - menuitem "首页" [ref=e9] [cursor=pointer]
      - menuitem "职位列表" [ref=e10] [cursor=pointer]
      - menuitem [ref=e11]:
        - img [ref=e14] [cursor=pointer]
  - main [ref=e16]:
    - generic [ref=e19]:
      - heading "用户注册" [level=2] [ref=e20]
      - generic [ref=e21]:
        - generic [ref=e22]:
          - generic [ref=e23]: "* 用户名"
          - generic [ref=e24]:
            - textbox "* 用户名" [ref=e27]:
              - /placeholder: 请输入用户名
            - generic [ref=e28]: 请输入用户名
        - generic [ref=e29]:
          - generic [ref=e30]: "* 密码"
          - generic [ref=e31]:
            - textbox "* 密码" [ref=e34]:
              - /placeholder: 请输入密码
            - generic [ref=e35]: 请输入密码
        - generic [ref=e36]:
          - generic [ref=e37]: "* 用户类型"
          - generic [ref=e38]:
            - generic [ref=e40] [cursor=pointer]:
              - generic:
                - combobox "* 用户类型" [ref=e42]
                - generic [ref=e43]: 请选择用户类型
              - img [ref=e46]
            - generic [ref=e48]: 请选择用户类型
        - button "注册" [active] [ref=e51] [cursor=pointer]:
          - generic [ref=e52]: 注册
        - button "已有账号？立即登录" [ref=e55] [cursor=pointer]:
          - generic [ref=e56]: 已有账号？立即登录
  - paragraph [ref=e58]: 人才招聘系统 © 2024
```

# Test source

```ts
  1  | const { test, expect } = require('@playwright/test');
  2  | 
  3  | test.describe('注册模块测试', () => {
  4  |   const baseUrl = 'http://localhost:5174';
  5  | 
  6  |   test('测试注册页面加载', async ({ page }) => {
  7  |     await page.goto(`${baseUrl}/register`);
  8  |     await page.waitForLoadState('networkidle');
  9  |     
  10 |     await expect(page).toHaveTitle('人才招聘系统');
  11 |     
  12 |     // 验证注册表单基本元素
  13 |     const usernameInput = page.locator('input[placeholder="请输入用户名"]');
  14 |     const passwordInput = page.locator('input[placeholder="请输入密码"]');
  15 |     await expect(usernameInput).toBeVisible();
  16 |     await expect(passwordInput).toBeVisible();
  17 |     
  18 |     // 验证注册按钮存在
  19 |     const registerBtn = page.locator('button.el-button--primary');
  20 |     await expect(registerBtn).toBeVisible();
  21 |   });
  22 | 
  23 |   test('测试注册页面跳转登录链接', async ({ page }) => {
  24 |     await page.goto(`${baseUrl}/register`);
  25 |     await page.waitForLoadState('networkidle');
  26 | 
  27 |     // 查找"已有账号？立即登录"链接
  28 |     const loginLink = page.locator('a', { hasText: '已有账号' });
  29 |     if (await loginLink.count() > 0) {
  30 |       await loginLink.first().click();
  31 |       await page.waitForURL(`${baseUrl}/login`, { timeout: 10000 });
  32 |       await expect(page).toHaveURL(`${baseUrl}/login`);
  33 |     } else {
  34 |       // 如果没有找到链接，跳过测试
  35 |       console.log('未找到"已有账号"链接');
  36 |     }
  37 |   });
  38 | 
  39 |   test('测试注册功能 - 用户名为空提交', async ({ page }) => {
  40 |     await page.goto(`${baseUrl}/register`);
  41 |     await page.waitForLoadState('networkidle');
  42 | 
  43 |     const registerBtn = page.locator('button.el-button--primary');
  44 |     await registerBtn.click();
  45 | 
  46 |     // 等待错误提示
  47 |     const errorMsg = page.locator('.el-message--error');
> 48 |     await errorMsg.waitFor({ timeout: 5000 });
     |                    ^ TimeoutError: locator.waitFor: Timeout 5000ms exceeded.
  49 |     await expect(errorMsg).toBeVisible();
  50 |   });
  51 | 
  52 |   test('测试注册功能 - 密码为空提交', async ({ page }) => {
  53 |     await page.goto(`${baseUrl}/register`);
  54 |     await page.waitForLoadState('networkidle');
  55 | 
  56 |     await page.fill('input[placeholder="请输入用户名"]', 'test_user');
  57 |     
  58 |     const registerBtn = page.locator('button.el-button--primary');
  59 |     await registerBtn.click();
  60 | 
  61 |     const errorMsg = page.locator('.el-message--error');
  62 |     await errorMsg.waitFor({ timeout: 5000 });
  63 |     await expect(errorMsg).toBeVisible();
  64 |   });
  65 | });
```