import { productImg, petImg, serviceImg, avatarImg } from '@/utils/placeholder'

export const mockProducts = [
  { id: 1, name: '皇家成犬粮 中型犬专用', category: 'food', brand: '皇家', price: 298.00, originalPrice: 358.00, images: [productImg({ category: 'food', name: '皇家成犬粮' })], description: '专为中型成犬设计的营养配方，富含优质蛋白质，支持肌肉发育和骨骼健康。', stock: 156, sales: 2341, rating: 4.8, reviewCount: 523 },
  { id: 2, name: '渴望六种鱼全猫粮', category: 'food', brand: '渴望', price: 428.00, originalPrice: 498.00, images: [productImg({ category: 'food', name: '渴望猫粮' })], description: '采用六种新鲜鱼类制作，高蛋白低碳水，满足猫咪天然食性需求。', stock: 89, sales: 1856, rating: 4.9, reviewCount: 412 },
  { id: 3, name: '智能发声互动球', category: 'toy', brand: 'PetSafe', price: 89.00, originalPrice: 119.00, images: [productImg({ category: 'toy', name: '互动球' })], description: '内置智能传感器，随机发声吸引宠物注意，有效缓解宠物独处焦虑。', stock: 234, sales: 3421, rating: 4.6, reviewCount: 876 },
  { id: 4, name: '猫抓板瓦楞纸沙发', category: 'toy', brand: 'KONG', price: 68.00, images: [productImg({ category: 'toy', name: '猫抓板' })], description: '优质瓦楞纸材质，满足猫咪磨爪天性，保护家具免受抓挠。', stock: 567, sales: 5678, rating: 4.7, reviewCount: 1234 },
  { id: 5, name: '宠物体温计 耳温枪', category: 'medical', brand: '福来恩', price: 158.00, images: [productImg({ category: 'medical', name: '耳温枪' })], description: '1秒快速测温，专为宠物耳道设计，安全无痛，居家必备医疗用品。', stock: 123, sales: 876, rating: 4.5, reviewCount: 234 },
  { id: 6, name: '宠物急救药箱套装', category: 'medical', brand: '宠爱家', price: 268.00, originalPrice: 328.00, images: [productImg({ category: 'medical', name: '急救药箱' })], description: '包含消毒液、纱布、绷带等20种急救用品，应对宠物常见意外情况。', stock: 78, sales: 432, rating: 4.8, reviewCount: 156 },
  { id: 7, name: '高端宠物项圈 真皮款', category: 'accessory', brand: 'Louis Dog', price: 188.00, images: [productImg({ category: 'accessory', name: '真皮项圈' })], description: '意大利进口真皮，手工缝制，舒适透气，彰显爱宠高贵气质。', stock: 45, sales: 234, rating: 4.9, reviewCount: 89 },
  { id: 8, name: '冻干生骨肉犬粮', category: 'food', brand: '巅峰', price: 568.00, images: [productImg({ category: 'food', name: '冻干犬粮' })], description: '新西兰进口，96%纯肉含量，冻干工艺锁住营养，还原生食本味。', stock: 67, sales: 1234, rating: 4.9, reviewCount: 345 },
]

export const mockLivePets = [
  { id: 1, name: '小奶糖', species: 'dog', breed: '金毛寻回犬', age: 3, gender: 'female', chipId: 'CHIP-2024-GR-001', pedigree: 'CKU-2024-123456', vaccineRecords: [{ id: 'v1', name: '狂犬疫苗', date: '2024-01-15', nextDate: '2025-01-15', hospital: '宠爱动物医院' }, { id: 'v2', name: '六联疫苗', date: '2024-02-20', nextDate: '2025-02-20', hospital: '宠爱动物医院' }], videoUrl: '', price: 8800.00, images: [petImg({ species: 'dog', name: '小奶糖' }), petImg({ species: 'dog', name: '小奶糖2' })], description: '性格温顺，已完成基础训练，适合家庭饲养。血统纯正，父母均为赛级犬。', healthStatus: '健康' },
  { id: 2, name: '咖啡', species: 'cat', breed: '布偶猫', age: 2, gender: 'male', chipId: 'CHIP-2024-RD-002', pedigree: 'CFA-2024-789012', vaccineRecords: [{ id: 'v3', name: '猫三联', date: '2024-03-10', nextDate: '2025-03-10', hospital: '爱宠医院' }, { id: 'v4', name: '狂犬疫苗', date: '2024-03-10', nextDate: '2025-03-10', hospital: '爱宠医院' }], videoUrl: '', price: 12800.00, images: [petImg({ species: 'cat', name: '咖啡' }), petImg({ species: 'cat', name: '咖啡2' })], description: '海双色布偶，性格粘人，已绝育。拥有CFA血统证书，品相极佳。', healthStatus: '健康' },
  { id: 3, name: '豆豆', species: 'dog', breed: '柯基犬', age: 1, gender: 'male', chipId: 'CHIP-2024-CG-003', pedigree: 'CKU-2024-345678', vaccineRecords: [{ id: 'v5', name: '狂犬疫苗', date: '2024-05-01', nextDate: '2025-05-01', hospital: '宠爱动物医院' }], videoUrl: '', price: 6800.00, images: [petImg({ species: 'dog', name: '豆豆' })], description: '活泼可爱的小柯基，双色均匀，小短腿超萌。性格开朗，易于训练。', healthStatus: '健康' },
  { id: 4, name: '雪球', species: 'cat', breed: '英国短毛猫', age: 1, gender: 'female', chipId: 'CHIP-2024-BS-004', vaccineRecords: [{ id: 'v6', name: '猫三联', date: '2024-04-15', nextDate: '2025-04-15', hospital: '萌宠医院' }], videoUrl: '', price: 5800.00, images: [petImg({ species: 'cat', name: '雪球' })], description: '蓝白双色英短，圆脸大眼，性格温和。适合新手铲屎官。', healthStatus: '健康' },
]

export const mockServices = [
  { id: 1, name: '精致美容套餐', type: 'grooming', description: '包含洗澡、剪毛、修甲、清洁耳道、挤肛门腺等全套美容服务，让您的爱宠焕然一新。', price: 198.00, duration: 120, images: [serviceImg({ type: 'grooming', name: '美容套餐' })] },
  { id: 2, name: '舒适SPA洗浴', type: 'bath', description: '采用进口宠物专用沐浴露，深层清洁毛发，配合按摩放松肌肉，让爱宠享受舒适洗浴体验。', price: 88.00, duration: 60, images: [serviceImg({ type: 'bath', name: 'SPA洗浴' })] },
  { id: 3, name: '温馨寄养服务', type: 'boarding', description: '提供独立寄养空间，专业看护人员24小时照料，每日提供运动和互动时间，让您安心出行。', price: 128.00, duration: 1440, images: [serviceImg({ type: 'boarding', name: '寄养服务' })] },
  { id: 4, name: '疫苗接种服务', type: 'vaccine', description: '由持证兽医进行疫苗接种，包含接种前健康检查，接种后观察及护理指导。', price: 158.00, duration: 30, images: [serviceImg({ type: 'vaccine', name: '疫苗接种' })] },
]

export const mockReviews = [
  { id: 1, userId: 1, orderId: 1, productId: 1, rating: 5, content: '狗粮质量很好，我家金毛特别爱吃，毛发也变得更有光泽了！', images: [], createdAt: '2024-03-15T10:30:00Z', userName: '爱宠人士', userAvatar: avatarImg('爱宠人士') },
  { id: 2, userId: 2, orderId: 2, serviceId: 1, rating: 5, content: '美容师很专业，服务态度超好，我家狗狗洗完后香香的，造型也很可爱！', images: [], createdAt: '2024-03-14T14:20:00Z', userName: '快乐铲屎官' },
]

export const mockTimeSlots = [
  { id: 't1', time: '09:00-11:00', available: true },
  { id: 't2', time: '11:00-13:00', available: true },
  { id: 't3', time: '14:00-16:00', available: true },
  { id: 't4', time: '16:00-18:00', available: false },
  { id: 't5', time: '18:00-20:00', available: true },
]

export const mockFosterRecords = [
  {
    id: 1, petId: 1, petName: '小奶糖', petBreed: '金毛寻回犬', storeId: 1, storeName: '朝阳旗舰店',
    checkinDate: '2026-05-20', expectedCheckoutDate: '2026-05-23', actualCheckoutDate: null,
    dailyFee: 128, deposit: 500, status: 1,
    createdAt: '2026-05-20T10:00:00Z',
  },
  {
    id: 2, petId: 3, petName: '豆豆', petBreed: '柯基犬', storeId: 1, storeName: '朝阳旗舰店',
    checkinDate: '2026-05-15', expectedCheckoutDate: '2026-05-17', actualCheckoutDate: '2026-05-17T14:00:00Z',
    dailyFee: 128, deposit: 500, status: 2,
    createdAt: '2026-05-15T09:00:00Z',
  },
  {
    id: 3, petId: 2, petName: '咖啡', petBreed: '布偶猫', storeId: 1, storeName: '朝阳旗舰店',
    checkinDate: '2026-05-28', expectedCheckoutDate: '2026-05-30', actualCheckoutDate: null,
    dailyFee: 128, deposit: 500, status: 0,
    createdAt: '2026-05-25T14:00:00Z',
  },
]

export const mockFosterLogs = {
  1: [
    { id: 101, fosterId: 1, date: '2026-05-20', foodAmount: '正常', stoolStatus: '正常', spiritStatus: '活泼', videoUrl: null, images: [] },
    { id: 102, fosterId: 1, date: '2026-05-21', foodAmount: '偏少', stoolStatus: '偏软', spiritStatus: '一般', videoUrl: null, images: [] },
    { id: 103, fosterId: 1, date: '2026-05-22', foodAmount: '正常', stoolStatus: '正常', spiritStatus: '活泼', videoUrl: null, images: [] },
    { id: 104, fosterId: 1, date: '2026-05-23', foodAmount: '偏多', stoolStatus: '正常', spiritStatus: '活泼', videoUrl: null, images: [] },
    { id: 105, fosterId: 1, date: '2026-05-24', foodAmount: '正常', stoolStatus: '正常', spiritStatus: '活泼', videoUrl: null, images: [] },
  ],
  2: [
    { id: 201, fosterId: 2, date: '2026-05-15', foodAmount: '正常', stoolStatus: '正常', spiritStatus: '活泼', videoUrl: null, images: [] },
    { id: 202, fosterId: 2, date: '2026-05-16', foodAmount: '正常', stoolStatus: '正常', spiritStatus: '活泼', videoUrl: null, images: [] },
  ],
  3: [],
}

export const mockNotifications = [
  { id: 1, title: '预约确认', content: '您的宠物美容预约（5月28日 09:00-11:00）已确认，请按时到店。', type: 'booking', isRead: false, createdAt: '2026-05-26T08:00:00Z' },
  { id: 2, title: '支付成功', content: '订单 ORD1716566400000 支付成功，我们将尽快为您发货。', type: 'order', isRead: false, createdAt: '2026-05-25T15:30:00Z' },
  { id: 3, title: '服务完工', content: '您的宠物美容服务已完成，请对本次服务进行评价。', type: 'service', isRead: true, createdAt: '2026-05-24T11:00:00Z' },
  { id: 4, title: '优惠券即将过期', content: '您的新人专享券将于3天后过期，请及时使用。', type: 'coupon', isRead: false, createdAt: '2026-05-23T09:00:00Z' },
  { id: 5, title: '寄养日志更新', content: '小奶糖的寄养日志已更新（5月22日），点击查看详情。', type: 'foster', isRead: true, createdAt: '2026-05-22T20:00:00Z' },
]
