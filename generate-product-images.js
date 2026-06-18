/**
 * 批量生成商品AI图片脚本
 * 使用 Pollinations.ai 免费图片生成API
 * 运行方式: node generate-product-images.js
 */

const https = require('https')
const http = require('http')
const fs = require('fs')
const path = require('path')
const crypto = require('crypto')

// 商品列表：id, name, 英文prompt描述
const products = [
  { id: 1,  name: 'iPhone 15 Pro Max',          prompt: 'Apple iPhone 15 Pro Max smartphone, titanium frame, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 2,  name: 'MacBook Pro 16 M3',           prompt: 'Apple MacBook Pro 16 inch M3 chip laptop, space black, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 3,  name: 'AirPods Pro 2',               prompt: 'Apple AirPods Pro 2nd generation wireless earbuds in charging case, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 4,  name: 'Samsung Galaxy S24 Ultra',     prompt: 'Samsung Galaxy S24 Ultra smartphone, titanium frame, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 5,  name: 'Sony WH-1000XM5',             prompt: 'Sony WH-1000XM5 wireless noise cancelling headphones, black color, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 6,  name: 'iPad Air M2',                 prompt: 'Apple iPad Air M2 chip tablet, blue color, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 7,  name: 'Nintendo Switch OLED',         prompt: 'Nintendo Switch OLED model console with dock and Joy-Con controllers, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 8,  name: 'DJI Mini 4 Pro',              prompt: 'DJI Mini 4 Pro drone folded compact, gray color, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 9,  name: 'Kindle Paperwhite 5',          prompt: 'Amazon Kindle Paperwhite 5 e-reader, black color, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 10, name: 'Bose QuietComfort Ultra',      prompt: 'Bose QuietComfort Ultra wireless headphones, black color, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 11, name: '华为Mate 60 Pro',              prompt: 'Huawei Mate 60 Pro smartphone, Kunlun glass, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 12, name: '小米14 Ultra',                prompt: 'Xiaomi 14 Ultra smartphone, Leica camera, black ceramic back, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 13, name: 'OPPO Find X7',                prompt: 'OPPO Find X7 smartphone, Hasselblad camera, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 14, name: 'vivo X100 Pro',               prompt: 'vivo X100 Pro smartphone, Zeiss camera, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 15, name: '荣耀Magic6',                  prompt: 'Honor Magic6 smartphone, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 16, name: '三星Galaxy S24',              prompt: 'Samsung Galaxy S24 smartphone, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 17, name: 'AirPods Max',                 prompt: 'Apple AirPods Max over-ear headphones, silver color, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 18, name: '索尼WH-1000XM5',              prompt: 'Sony WH-1000XM5 wireless noise cancelling headphones, silver color, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 19, name: 'Bose QC45',                   prompt: 'Bose QC45 QuietComfort 45 wireless headphones, triple black, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 20, name: 'Apple Watch Ultra 2',          prompt: 'Apple Watch Ultra 2 titanium case with orange Alpine Loop, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 21, name: '小米手环8 Pro',               prompt: 'Xiaomi Mi Band 8 Pro fitness tracker with metal strap, black color, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 22, name: '美的空调 大1匹变频',           prompt: 'Midea air conditioner wall mounted unit, white modern design, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 23, name: '海尔洗衣机 10kg滚筒',         prompt: 'Haier front loading washing machine 10kg capacity, silver color, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 24, name: 'iPad Pro 12.9 M2芯片',        prompt: 'Apple iPad Pro 12.9 inch M2 chip, space gray, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 25, name: 'Kindle Paperwhite 5',          prompt: 'Amazon Kindle Paperwhite 5 e-reader, warm light, signature edition, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 26, name: 'Nintendo Switch OLED',         prompt: 'Nintendo Switch OLED model console with white Joy-Con, docked mode, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 27, name: 'PS5 Slim 光驱版',             prompt: 'PlayStation 5 Slim disc edition console with DualSense controller, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 28, name: 'OPPO Find X7 Ultra',          prompt: 'OPPO Find X7 Ultra smartphone, Hasselblad camera system, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 29, name: 'vivo X100 Pro',               prompt: 'vivo X100 Pro smartphone, Zeiss T* coating lens, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 30, name: '荣耀Magic6 Pro',              prompt: 'Honor Magic6 Pro smartphone, eagle eye camera, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 31, name: 'Google Pixel 8 Pro',          prompt: 'Google Pixel 8 Pro smartphone, porcelain color, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 32, name: '一加12',                      prompt: 'OnePlus 12 smartphone, Flowy Emerald color, Hasselblad camera, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 33, name: '小米平板6S Pro',             prompt: 'Xiaomi Pad 6S Pro tablet, black color, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 34, name: '华为MatePad Pro 13.2',        prompt: 'Huawei MatePad Pro 13.2 inch tablet, golden black, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 35, name: '三星Galaxy Tab S9+',          prompt: 'Samsung Galaxy Tab S9+ tablet, graphite color, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 36, name: '华为Watch GT 4 Pro',          prompt: 'Huawei Watch GT 4 Pro, titanium case with black fluor elastomer strap, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 37, name: 'Garmin Fenix 7X Solar',       prompt: 'Garmin Fenix 7X Solar GPS watch, dark gray titanium with black band, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 38, name: '三星Galaxy Watch 6 Classic',   prompt: 'Samsung Galaxy Watch 6 Classic, stainless steel case with leather band, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 39, name: 'Apple AirPods 3代',           prompt: 'Apple AirPods 3rd generation wireless earbuds in open charging case, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 40, name: 'Bose QuietComfort Ultra',      prompt: 'Bose QuietComfort Ultra wireless headphones, midnight black, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 41, name: '森海塞尔Momentum 4',          prompt: 'Sennheiser Momentum 4 Wireless headphones, graphite color, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 42, name: '华为MateBook X Pro',          prompt: 'Huawei MateBook X Pro laptop, ink blue, ultra slim, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 43, name: '华硕ROG 幻16 Air',            prompt: 'ASUS ROG Zephyrus G16 gaming laptop, off black, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 44, name: '惠普Spectre x360 14',         prompt: 'HP Spectre x360 14 convertible laptop, nightfall black, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 45, name: '微软Surface Laptop 5',        prompt: 'Microsoft Surface Laptop 5, sage color, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 46, name: '戴尔U2723QE 27寸4K',         prompt: 'Dell U2723QE 27 inch 4K USB-C monitor, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 47, name: 'LG 27GP850 27寸电竞',         prompt: 'LG 27GP850 27 inch gaming monitor, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 48, name: '小米显示器 27寸 165Hz',       prompt: 'Xiaomi 27 inch 165Hz gaming monitor, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 49, name: '罗技MX Master 3S',            prompt: 'Logitech MX Master 3S wireless mouse, graphite color, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 50, name: 'HHKB Professional HYBRID',     prompt: 'HHKB Professional HYBRID Type-S keyboard, white color, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 51, name: 'Keychron K2 Pro',             prompt: 'Keychron K2 Pro mechanical keyboard, brown switch, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 52, name: '小米电视 S Pro 75寸',         prompt: 'Xiaomi TV S Pro 75 inch smart TV, metal bezel-less design, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 53, name: 'TCL 85Q10G MiniLED',          prompt: 'TCL 85Q10G Mini LED 85 inch smart TV, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 54, name: '索尼X95L 65寸OLED',           prompt: 'Sony Bravia X95L 65 inch OLED TV, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 55, name: '西门子冰箱 BCD-630W',         prompt: 'Siemens BCD-630W French door refrigerator, stainless steel, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 56, name: '卡萨帝冰箱 原石系列BCD-555',  prompt: 'Casarte BCD-555 original stone series refrigerator, panel design, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 57, name: '美的微晶一周鲜 BCD-518',      prompt: 'Midea BCD-518 micro-crystal fresh refrigerator, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 58, name: '小天鹅洗烘一体 TG100V88',     prompt: 'Little Swan TG100V88 washer dryer combo machine, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 59, name: '松下洗衣机 XQG100-L169',      prompt: 'Panasonic XQG100-L169 front load washing machine, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 60, name: '西门子洗烘套装 WN54A1X00W',   prompt: 'Siemens WN54A1X00W washer dryer set, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 61, name: '大金空调 FTXJ335SC-W',        prompt: 'Daikin FTXJ335SC-W inverter air conditioner, white, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 62, name: '小米空调 巨省电Pro',           prompt: 'Xiaomi Super Energy Saving Pro air conditioner, white, professional product photography, white background, studio lighting, high quality, 4K' },
  { id: 63, name: '美的酷金 KFR-35GW',           prompt: 'Midea Cool Gold KFR-35GW air conditioner, gold white, professional product photography, white background, studio lighting, high quality, 4K' }
]

const UPLOAD_DIR = path.join(__dirname, '..', 'src', 'main', 'resources', 'public', 'upload')

// 确保上传目录存在
if (!fs.existsSync(UPLOAD_DIR)) {
  fs.mkdirSync(UPLOAD_DIR, { recursive: true })
}

function downloadImage(url, filepath) {
  return new Promise((resolve, reject) => {
    const protocol = url.startsWith('https') ? https : http
    const file = fs.createWriteStream(filepath)
    
    // 添加超时处理
    const timeout = setTimeout(() => {
      file.destroy()
      reject(new Error('Download timeout'))
    }, 60000) // 60秒超时

    protocol.get(url, (response) => {
      clearTimeout(timeout)
      
      // 处理重定向
      if (response.statusCode >= 300 && response.statusCode < 400 && response.headers.location) {
        downloadImage(response.headers.location, filepath).then(resolve).catch(reject)
        return
      }

      if (response.statusCode !== 200) {
        reject(new Error(`Status: ${response.statusCode}`))
        return
      }

      const totalSize = parseInt(response.headers['content-length'] || '0', 10)
      let downloadedSize = 0

      response.on('data', (chunk) => {
        downloadedSize += chunk.length
        if (totalSize > 0) {
          process.stdout.write(`\r  [${filepath.split('/').pop()}] ${Math.round(downloadedSize/1024)}KB/${Math.round(totalSize/1024)}KB`)
        }
      })

      response.pipe(file)
      file.on('finish', () => {
        file.close()
        resolve()
      })
    }).on('error', (err) => {
      clearTimeout(timeout)
      fs.unlink(filepath, () => {}) // 删除不完整文件
      reject(err)
    })
  })
}

async function generateImage(product, index) {
  const filename = `${crypto.randomUUID()}.jpg`
  const filepath = path.join(UPLOAD_DIR, filename)
  
  // 使用 Pollinations.ai 免费图片生成API
  const encodedPrompt = encodeURIComponent(`${product.prompt}, commercial product photo`)
  const imageUrl = `https://image.pollinations.ai/prompt/${encodedPrompt}?width=512&height=512&nologo=true&seed=${product.id}`

  try {
    await downloadImage(imageUrl, filepath)
    
    // 验证文件是否有效（大于5KB）
    const stats = fs.statSync(filepath)
    if (stats.size < 5000) {
      throw new Error('Generated image too small, may be error page')
    }
    
    return { id: product.id, name: product.name, filename, success: true }
  } catch (err) {
    return { id: product.id, name: product.name, filename: null, success: false, error: err.message }
  }
}

async function main() {
  console.log(`\n========================================`)
  console.log(`  商品AI图片批量生成工具`)
  console.log(`  共 ${products.length} 个商品待处理`)
  console.log(`  图片保存目录: ${UPLOAD_DIR}`)
  console.log(`========================================\n`)

  const results = []
  let successCount = 0
  let failCount = 0

  for (let i = 0; i < products.length; i++) {
    const product = products[i]
    process.stdout.write(`[${i + 1}/${products.length}] 生成 "${product.name}" 的图片... `)
    
    const result = await generateImage(product, i)
    results.push(result)
    
    if (result.success) {
      successCount++
      console.log(` ✓ 完成 -> /upload/${result.filename}`)
    } else {
      failCount++
      console.log(` ✗ 失败: ${result.error}`)
    }
    
    // 避免请求过快，间隔500ms
    if (i < products.length - 1) {
      await new Promise(r => setTimeout(r, 500))
    }
  }

  console.log(`\n========================================`)
  console.log(`  生成完成! 成功: ${successCount}, 失败: ${failCount}`)
  console.log(`========================================\n`)

  // 输出SQL更新语句
  console.log('-- 以下SQL语句用于更新数据库中的商品图片路径:\n')
  const sqlStatements = results
    .filter(r => r.success)
    .map(r => `UPDATE product SET main_image = '/upload/${r.filename}' WHERE id = ${r.id}; -- ${r.name}`)
  
  sqlStatements.forEach(sql => console.log(sql))
  
  // 同时输出完整的UPDATE语句块
  console.log('\n-- ===== 完整的批量更新SQL =====')
  console.log(sqlStatements.join('\n'))
}

main().catch(err => {
  console.error('脚本执行出错:', err)
  process.exit(1)
})
