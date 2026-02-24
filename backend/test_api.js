const http = require('http');

function request(options, data) {
  return new Promise((resolve, reject) => {
    const req = http.request(options, (res) => {
      let body = '';
      res.on('data', (chunk) => body += chunk);
      res.on('end', () => {
        try {
          resolve({ statusCode: res.statusCode, body: JSON.parse(body) });
        } catch (e) {
          resolve({ statusCode: res.statusCode, body: body });
        }
      });
    });

    req.on('error', (e) => reject(e));
    if (data) {
      req.write(JSON.stringify(data));
    }
    req.end();
  });
}

async function test() {
  try {
    console.log('Testing Login...');
    const loginRes = await request({
      hostname: 'localhost',
      port: 8080,
      path: '/api/user/login',
      method: 'POST',
      headers: { 'Content-Type': 'application/json' }
    }, { code: 'test_openid' });
    
    console.log('Login Response:', JSON.stringify(loginRes.body, null, 2));

    if (loginRes.body.code === 200) {
      const userId = loginRes.body.data.userId;
      console.log('UserId:', userId);

      console.log('\nTesting Ledger List...');
      const listRes = await request({
        hostname: 'localhost',
        port: 8080,
        path: `/api/ledger/list?userId=${userId}`,
        method: 'GET'
      });
      console.log('Ledger List Response:', JSON.stringify(listRes.body, null, 2));

      console.log('\nTesting Create Ledger...');
      const createRes = await request({
        hostname: 'localhost',
        port: 8080,
        path: '/api/ledger/create',
        method: 'POST',
        headers: { 'Content-Type': 'application/json' }
      }, {
        userId: userId,
        title: '测试礼单 ' + new Date().toISOString(),
        eventDate: '2026-10-01',
        type: '婚礼',
        status: '0'
      });
      console.log('Create Ledger Response:', JSON.stringify(createRes.body, null, 2));

      if (createRes.body.code === 200) {
        // Get the ledger list again to find the created ledger ID
        const listRes2 = await request({
          hostname: 'localhost',
          port: 8080,
          path: `/api/ledger/list?userId=${userId}`,
          method: 'GET'
        });
        const ledgerId = listRes2.body.data[0].id;
        console.log('Created Ledger ID:', ledgerId);

        console.log('\nTesting Add Record...');
        const addRecordRes = await request({
          hostname: 'localhost',
          port: 8080,
          path: '/api/record/add',
          method: 'POST',
          headers: { 'Content-Type': 'application/json' }
        }, {
          ledgerId: ledgerId,
          guestName: '张三',
          amount: 500,
          remark: '现金'
        });
        console.log('Add Record Response:', JSON.stringify(addRecordRes.body, null, 2));

        console.log('\nTesting Record List...');
        const recordListRes = await request({
          hostname: 'localhost',
          port: 8080,
          path: `/api/record/list?ledgerId=${ledgerId}`,
          method: 'GET'
        });
        console.log('Record List Response:', JSON.stringify(recordListRes.body, null, 2));
      }
    }

  } catch (err) {
    console.error('Test failed:', err);
  }
}

test();
