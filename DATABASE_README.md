# دیتابیس Room در پروژه Jibino

این پروژه از Room Database برای مدیریت داده‌ها استفاده می‌کند.

## ساختار دیتابیس

### Entity (موجودیت)
- `Transaction`: موجودیت تراکنش با فیلدهای id، description، amount، type، category، date و createdAt

### DAO (Data Access Object)
- `TransactionDao`: رابط دسترسی به داده‌های تراکنش با عملیات CRUD

### Database
- `AppDatabase`: کلاس اصلی دیتابیس Room (نسخه 4)

### Repository
- `TransactionRepository`: لایه مدیریت داده‌های تراکنش

### ViewModel
- `TransactionViewModel`: مدیریت state و عملیات UI تراکنش‌ها

## نحوه استفاده

### مدیریت تراکنش‌ها
```kotlin
// افزودن تراکنش جدید
transactionViewModel.addTransaction(
    description = "خرید از سوپرمارکت",
    amount = 150000.0,
    type = TransactionType.EXPENSE,
    category = "غذا",
    date = System.currentTimeMillis()
)

// جستجوی تراکنش‌ها
transactionViewModel.searchTransactions("غذا")

// دریافت تراکنش‌ها بر اساس نوع
transactionViewModel.getTransactionsByType(TransactionType.INCOME)

// دریافت تراکنش‌ها بر اساس دسته‌بندی
transactionViewModel.getTransactionsByCategory("غذا")
```

## ویژگی‌های پیاده‌سازی شده

### مدیریت تراکنش‌ها
- ✅ افزودن تراکنش جدید (درآمد/هزینه)
- ✅ نمایش لیست تراکنش‌ها
- ✅ حذف تراکنش
- ✅ جستجوی تراکنش‌ها
- ✅ فیلتر بر اساس نوع (درآمد/هزینه)
- ✅ فیلتر بر اساس دسته‌بندی
- ✅ محاسبه مجموع درآمد و هزینه
- ✅ نمایش موجودی

### ویژگی‌های عمومی
- ✅ رابط کاربری فارسی
- ✅ استفاده از Jetpack Compose

### دریافت خودکار تراکنش‌ها از پیامک
- ✅ تجزیه خودکار پیامک‌های بانکی
- ✅ شناسایی الگوهای مختلف پیامک‌های بانکی
- ✅ استخراج اطلاعات تراکنش (مبلغ، تاریخ، نوع)
- ✅ اضافه کردن خودکار تراکنش‌ها به دیتابیس
- ✅ مدیریت مجوزهای SMS
- ✅ تنظیمات فعال/غیرفعال کردن import خودکار

#### الگوهای پشتیبانی شده:
```
# الگوی اصلی (شماره حساب با نقطه)
10.9350270.1 -12,200 06/08 11:07 20,008,000 :مانده
10.9350270.1 +50,000 06/08 20,008,000 :مانده

# الگوی ساده (بدون شماره حساب)
-12,200 06/08 20,008,000 :مانده

# الگوی جدید (شماره حساب طولانی، تاریخ شمسی)
500870005385707003 4,059,000- 1404/6/14-11:55 3,880,697:مانده
500870005385707003 4,059,000- 1404/6/14 3,880,697:مانده
```

#### نحوه استفاده:
```kotlin
// بررسی پیامک بانکی
val isBankSms = SmsParser.isBankTransaction(smsBody)

// تجزیه تراکنش
val transaction = SmsParser.parseTransaction(smsBody)

// مدیریت مجوزها
val hasPermission = PermissionManager.hasSmsPermission(context)
```
- ✅ استفاده از ViewModel و StateFlow
- ✅ استفاده از Coroutines
- ✅ Migration خودکار دیتابیس

## وابستگی‌های اضافه شده

- Room Runtime
- Room KTX
- Room Compiler (KSP)
- KSP Plugin

## نحوه اجرا

1. پروژه را build کنید
2. اپلیکیشن را اجرا کنید
3. از دکمه "افزودن کاربر" برای افزودن کاربر جدید استفاده کنید
4. کاربران در لیست نمایش داده می‌شوند
