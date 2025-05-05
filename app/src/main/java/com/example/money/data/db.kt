package com.example.money.data

import android.content.Context
import androidx.compose.ui.graphics.Color
import com.example.money.data.datastore.AppPreferences
import com.example.money.data.models.Category
import com.example.money.data.models.Expense
import com.example.money.data.models.KeywordMapping
import io.realm.kotlin.Realm
import io.realm.kotlin.RealmConfiguration
import kotlinx.coroutines.flow.first

// Singleton Realm Database Instance
object Database {
    private val config = RealmConfiguration.Builder(
        schema = setOf(Expense::class, Category::class, KeywordMapping::class)
    )
        .deleteRealmIfMigrationNeeded() // Auto-deletes if schema changes (optional)
        .build()


    val db: Realm by lazy { Realm.open(config) }
}

val db = Database.db
val defaultCategories = listOf(
    // 🍔 Daily Essentials & Recurring Expenses
    Category("Food & Dining", Color(0xFFE57373)),             // Light Red
    Category("Groceries", Color(0xFFFFCC80)),                 // Lighter Orange
    Category("Transport", Color(0xFF64B5F6)),                 // Blue
    Category("Shopping", Color(0xFFBA68C8)),                  // Purple
    Category("Bills & Utilities", Color(0xFFFFB74D)),         // Orange
    Category("Rent & Housing", Color(0xFFBCAAA4)),            // Brownish Gray
    Category("Health", Color(0xFFEF5350)),                    // Bright Red

    // 💰 Financial Management
    Category("Income", Color(0xFF81C784)),                    // Green
    Category("Transfers", Color(0xFF4DB6AC)),                 // Teal
    Category("Cash Withdrawal", Color(0xFF90A4AE)),           // Blue Gray
    Category("Investments", Color(0xFF4CAF50)),               // Stronger Green
    Category("Loans & EMIs", Color(0xFFFF7043)),              // Dark Orange/Coral

    // 🎮 Leisure & Lifestyle
    Category("Entertainment", Color(0xFF9575CD)),             // Deep Purple
    Category("Travel", Color(0xFF7986CB)),                    // Indigo
    Category("Education", Color(0xFFFFA726)),                 // Deep Orange
    Category("Personal Care", Color(0xFFF06292)),             // Pink
    Category("Fitness & Wellness", Color(0xFF8BC34A)),        // Lime Green

    // 💼 Work & Business (if applicable)
    Category("Work Related", Color(0xFF4FC3F7)),              // Light Blue
    Category("Business Expenses", Color(0xFF6D4C41)),         // Dark Brown

    // 🎁 Other / Less Frequent
    Category(
        "Gifts",
        Color(0xFFE040FB)
    ),                     // Brighter Pink/Purple (NEW - previously in defaultMappings but missing from categories)
    Category(
        "Donations & Charity",
        Color(0xFF81D4FA)
    ),        // Soft Blue (NEW - previously just "Donations" / "Charity")
    Category(
        "Home Services",
        Color(0xFFB39DDB)
    ),             // Light Purple (NEW - previously had keywords but no category)

    // ❓ Fallback
    Category(
        "Uncategorized",
        Color.Gray
    ) // Renamed from "Miscellaneous" for consistency with original list
)

val defaultMappings = listOf(
    // 🛒 Food & Dining
    KeywordMapping.create("zomato", "Food & Dining"), // Corrected category name
    KeywordMapping.create("swiggy", "Food & Dining"), // Corrected category name
    KeywordMapping.create("dominos", "Food & Dining"), // Corrected category name
    KeywordMapping.create("mcdonalds", "Food & Dining"), // Corrected category name
    KeywordMapping.create("pizza hut", "Food & Dining"), // Corrected category name
    KeywordMapping.create("ubereats", "Food & Dining"), // Corrected category name
    KeywordMapping.create("kfc", "Food & Dining"), // Corrected category name
    KeywordMapping.create("burger king", "Food & Dining"), // Corrected category name
    KeywordMapping.create("cafecoffee", "Food & Dining"), // Corrected category name
    KeywordMapping.create("starbucks", "Food & Dining"), // Corrected category name
    KeywordMapping.create("theobroma", "Food & Dining"),
    KeywordMapping.create("naturals", "Food & Dining"), // "Natural Ice Cream" shortened
    KeywordMapping.create("biryani", "Food & Dining"),
    KeywordMapping.create("bademiya", "Food & Dining"),
    KeywordMapping.create("pav bhaji", "Food & Dining"),
    KeywordMapping.create("vada pav", "Food & Dining"),
    KeywordMapping.create("dabbawala", "Food & Dining"),
    KeywordMapping.create("restaurant", "Food & Dining"),
    KeywordMapping.create("cafe", "Food & Dining"),
    KeywordMapping.create("dine", "Food & Dining"),

    // 🍎 Groceries
    KeywordMapping.create("groceries", "Groceries"),
    KeywordMapping.create("bigbasket", "Groceries"),
    KeywordMapping.create("zepto", "Groceries"),
    KeywordMapping.create("blinkit", "Groceries"),
    KeywordMapping.create("jiomart", "Groceries"),
    KeywordMapping.create("d-mart", "Groceries"),
    KeywordMapping.create("reliance fresh", "Groceries"),
    KeywordMapping.create("more retail", "Groceries"),
    KeywordMapping.create("supermarket", "Groceries"),
    KeywordMapping.create("kirana", "Groceries"),
    KeywordMapping.create("freshto", "Groceries"),
    KeywordMapping.create("milk", "Groceries"),
    KeywordMapping.create("vegetables", "Groceries"),
    KeywordMapping.create("fruits", "Groceries"),
    KeywordMapping.create("stor", "Groceries"), // Added from your list
    KeywordMapping.create("pharmacy (grocery)", "Groceries"), // Clarified for grocery usage

    // 🚗 Transport
    KeywordMapping.create("uber", "Transport"),
    KeywordMapping.create("ola", "Transport"),
    KeywordMapping.create("rapido", "Transport"),
    KeywordMapping.create("redbus", "Transport"),
    KeywordMapping.create("blablacar", "Transport"),
    KeywordMapping.create("chalo", "Transport"),
    KeywordMapping.create("irctc", "Transport"),
    KeywordMapping.create("railways", "Transport"),
    KeywordMapping.create("train", "Transport"),
    KeywordMapping.create("m-indicator", "Transport"),
    KeywordMapping.create("metro", "Transport"),
    KeywordMapping.create("best", "Transport"),
    KeywordMapping.create("auto", "Transport"),
    KeywordMapping.create("taxi", "Transport"),
    KeywordMapping.create("ferry", "Transport"),
    KeywordMapping.create("monorail", "Transport"),
    KeywordMapping.create("fuel", "Transport"),
    KeywordMapping.create("petrol", "Transport"),
    KeywordMapping.create("diesel", "Transport"),
    KeywordMapping.create("parking", "Transport"),
    KeywordMapping.create("toll", "Transport"),

    // 🛍️ Shopping
    KeywordMapping.create("amazon", "Shopping"),
    KeywordMapping.create("flipkart", "Shopping"),
    KeywordMapping.create("myntra", "Shopping"),
    KeywordMapping.create("ajio", "Shopping"),
    KeywordMapping.create("nykaa", "Shopping"),
    KeywordMapping.create("meesho", "Shopping"),
    KeywordMapping.create("snapdeal", "Shopping"),
    KeywordMapping.create("jiomart (non-grocery)", "Shopping"), // If it's not groceries
    KeywordMapping.create("reliance", "Shopping"), // Covers trends, digital, etc.
    KeywordMapping.create("electronics", "Shopping"),
    KeywordMapping.create("apparel", "Shopping"),
    KeywordMapping.create("footwear", "Shopping"),
    KeywordMapping.create("books", "Shopping"), // General books
    KeywordMapping.create("stationery", "Shopping"),
    KeywordMapping.create("jewelry", "Shopping"),
    KeywordMapping.create("homeware", "Shopping"),
    KeywordMapping.create("gadgets", "Shopping"),
    KeywordMapping.create("mall", "Shopping"),
    KeywordMapping.create("store", "Shopping"), // Generic store purchases

    // 🎬 Entertainment
    KeywordMapping.create("netflix", "Entertainment"),
    KeywordMapping.create("hotstar", "Entertainment"),
    KeywordMapping.create("prime video", "Entertainment"),
    KeywordMapping.create("spotify", "Entertainment"),
    KeywordMapping.create("gaana", "Entertainment"),
    KeywordMapping.create("zee5", "Entertainment"),
    KeywordMapping.create("bookmyshow", "Entertainment"),
    KeywordMapping.create("sonyliv", "Entertainment"),
    KeywordMapping.create("cinema", "Entertainment"),
    KeywordMapping.create("inox", "Entertainment"),
    KeywordMapping.create("pvr", "Entertainment"),
    KeywordMapping.create("cinepolis", "Entertainment"),
    KeywordMapping.create("youtube", "Entertainment"),
    KeywordMapping.create("movies", "Entertainment"),
    KeywordMapping.create("theatre", "Entertainment"),
    KeywordMapping.create("concert", "Entertainment"),
    KeywordMapping.create("event", "Entertainment"),
    KeywordMapping.create("gaming", "Entertainment"),
    KeywordMapping.create("subscription", "Entertainment"), // For entertainment subscriptions

    // 🧾 Bills & Utilities (Corrected category name)
    KeywordMapping.create("electricity", "Bills & Utilities"),
    KeywordMapping.create("recharge", "Bills & Utilities"),
    KeywordMapping.create("broadband", "Bills & Utilities"),
    KeywordMapping.create("airtel", "Bills & Utilities"),
    KeywordMapping.create("jio", "Bills & Utilities"),
    KeywordMapping.create("bsnl", "Bills & Utilities"),
    KeywordMapping.create("datacard", "Bills & Utilities"),
    KeywordMapping.create("tatasky", "Bills & Utilities"),
    KeywordMapping.create("dth", "Bills & Utilities"),
    KeywordMapping.create("postpaid", "Bills & Utilities"),
    KeywordMapping.create("mgl gas", "Bills & Utilities"),
    KeywordMapping.create("ad retailing", "Bills & Utilities"),
    KeywordMapping.create("mahavitaran", "Bills & Utilities"),
    KeywordMapping.create("mtnl", "Bills & Utilities"),
    KeywordMapping.create("water bill", "Bills & Utilities"),
    KeywordMapping.create("property tax", "Bills & Utilities"),
    KeywordMapping.create("gas bill", "Bills & Utilities"),
    KeywordMapping.create("phone bill", "Bills & Utilities"),
    KeywordMapping.create("internet bill", "Bills & Utilities"),
    KeywordMapping.create("utility", "Bills & Utilities"),

    // ✈️ Travel
    KeywordMapping.create("makemytrip", "Travel"),
    KeywordMapping.create("goibibo", "Travel"),
    KeywordMapping.create("yatra", "Travel"),
    KeywordMapping.create("airindia", "Travel"),
    KeywordMapping.create("indigo", "Travel"),
    KeywordMapping.create("vistara", "Travel"),
    KeywordMapping.create("cleartrip", "Travel"),
    KeywordMapping.create("oyo rooms", "Travel"),
    KeywordMapping.create("agoda", "Travel"),
    KeywordMapping.create("booking.com", "Travel"),
    KeywordMapping.create("travel", "Travel"),
    KeywordMapping.create("flight", "Travel"),
    KeywordMapping.create("hotel", "Travel"),
    KeywordMapping.create("train ticket", "Travel"),
    KeywordMapping.create("bus ticket", "Travel"),
    KeywordMapping.create("visa", "Travel"),
    KeywordMapping.create("foreign exchange", "Travel"),
    KeywordMapping.create("vacation", "Travel"),

    // 💼 Income
    KeywordMapping.create("salary", "Income"),
    KeywordMapping.create("stipend", "Income"),
    KeywordMapping.create("credit", "Income"),
    KeywordMapping.create("deltecs", "Income"),
    KeywordMapping.create("rebate", "Income"),
    KeywordMapping.create("incentive", "Income"),
    KeywordMapping.create("bonus", "Income"),
    KeywordMapping.create("refund", "Income"),
    KeywordMapping.create("freelance", "Income"),
    KeywordMapping.create("commission", "Income"),
    KeywordMapping.create("loan disbursed", "Income"),
    KeywordMapping.create("interest received", "Income"),
    KeywordMapping.create("dividend", "Income"),
    KeywordMapping.create("payment received", "Income"),

    // 🏧 ATM & Cash Withdrawal (Corrected category name)
    KeywordMapping.create("atm", "Cash Withdrawal"),
    KeywordMapping.create("cash", "Cash Withdrawal"),
    KeywordMapping.create("withdrawal", "Cash Withdrawal"),
    KeywordMapping.create("deposit cash", "Cash Withdrawal"),

    // 🔄 Transfers
    KeywordMapping.create("upi", "Transfers"),
    KeywordMapping.create("neft", "Transfers"),
    KeywordMapping.create("rtgs", "Transfers"),
    KeywordMapping.create("imps", "Transfers"),
    KeywordMapping.create("phonepe", "Transfers"),
    KeywordMapping.create("gpay", "Transfers"),
    KeywordMapping.create("google pay", "Transfers"),
    KeywordMapping.create("paytm", "Transfers"),
    KeywordMapping.create("bhim", "Transfers"),
    KeywordMapping.create("bank transfer", "Transfers"),
    KeywordMapping.create("payment gateway", "Transfers"),
    KeywordMapping.create("razorpay", "Transfers"),
    KeywordMapping.create("stripe", "Transfers"),
    KeywordMapping.create("sent to", "Transfers"),
    KeywordMapping.create("received from", "Transfers"),
    KeywordMapping.create("wallet", "Transfers"),

    // 🏥 Health
    KeywordMapping.create("pharmacy", "Health"),
    KeywordMapping.create("medplus", "Health"),
    KeywordMapping.create("apollo pharmacy", "Health"),
    KeywordMapping.create("practo", "Health"),
    KeywordMapping.create("1mg", "Health"),
    KeywordMapping.create("pharmeasy", "Health"),
    KeywordMapping.create("doctor", "Health"),
    KeywordMapping.create("hospital", "Health"),
    KeywordMapping.create("clinic", "Health"),
    KeywordMapping.create("labs", "Health"),
    KeywordMapping.create("pathology", "Health"),
    KeywordMapping.create("dentist", "Health"),
    KeywordMapping.create("optician", "Health"),
    KeywordMapping.create("medicines", "Health"),
    KeywordMapping.create("consultation", "Health"),
    KeywordMapping.create("tests", "Health"),
    KeywordMapping.create("medical", "Health"),
    KeywordMapping.create("therapy", "Health"),
    KeywordMapping.create("insurance premium", "Health"),

    // 🧑‍🎓 Education
    KeywordMapping.create("govt scholarship", "Education"), // More specific keyword
    KeywordMapping.create("scholarship", "Education"),
    KeywordMapping.create("fee", "Education"),
    KeywordMapping.create("tuition", "Education"),
    KeywordMapping.create("coaching", "Education"),
    KeywordMapping.create("university", "Education"),
    KeywordMapping.create("college", "Education"),
    KeywordMapping.create("school", "Education"),
    KeywordMapping.create("byju's", "Education"),
    KeywordMapping.create("unacademy", "Education"),
    KeywordMapping.create("vedantu", "Education"),
    KeywordMapping.create("course", "Education"),
    KeywordMapping.create("exam", "Education"),
    KeywordMapping.create("educational books", "Education"), // Specific for education

    // 🏠 Rent & Housing (Corrected category name)
    KeywordMapping.create("rent", "Rent & Housing"),
    KeywordMapping.create("no broker", "Rent & Housing"),
    KeywordMapping.create("housing.com", "Rent & Housing"),
    KeywordMapping.create("99acres", "Rent & Housing"),
    KeywordMapping.create("magicbricks", "Rent & Housing"),
    KeywordMapping.create("real estate", "Rent & Housing"),
    KeywordMapping.create("maintenance", "Rent & Housing"),
    KeywordMapping.create("society charges", "Rent & Housing"),
    KeywordMapping.create("brokerage (housing)", "Rent & Housing"), // Specific for housing
    KeywordMapping.create("home loan emi", "Rent & Housing"), // Can be specific for housing loans

    // 📈 Investments (New Category - keywords added)
    KeywordMapping.create("sip", "Investments"),
    KeywordMapping.create("mutual fund", "Investments"),
    KeywordMapping.create("stocks", "Investments"),
    KeywordMapping.create("shares", "Investments"),
    KeywordMapping.create("demat", "Investments"),
    KeywordMapping.create("investment", "Investments"),
    KeywordMapping.create("equity", "Investments"),
    KeywordMapping.create("gold", "Investments"),
    KeywordMapping.create("cryptocurrency", "Investments"),
    KeywordMapping.create("ppf", "Investments"),
    KeywordMapping.create("fd", "Investments"),
    KeywordMapping.create("rd", "Investments"),
    KeywordMapping.create(
        "brokerage (investment)",
        "Investments"
    ), // Specific for investment brokerage

    // 💸 Loans & EMIs (New Category - keywords added)
    KeywordMapping.create("emi", "Loans & EMIs"),
    KeywordMapping.create("loan", "Loans & EMIs"),
    KeywordMapping.create("personal loan", "Loans & EMIs"),
    KeywordMapping.create("car loan", "Loans & EMIs"),
    KeywordMapping.create("education loan", "Loans & EMIs"),
    KeywordMapping.create("bajaj finserv", "Loans & EMIs"),
    KeywordMapping.create("hdfc bank emi", "Loans & EMIs"), // Specific bank loan
    KeywordMapping.create("sbi loan", "Loans & EMIs"), // Specific bank loan
    KeywordMapping.create("icici bank", "Loans & EMIs"), // Major bank (can be for loans)
    KeywordMapping.create("credit card payment", "Loans & EMIs"),
    KeywordMapping.create("debt repayment", "Loans & EMIs"),
    KeywordMapping.create("interest paid", "Loans & EMIs"),

    // ✨ Personal Care (New Category - keywords added)
    KeywordMapping.create("salon", "Personal Care"),
    KeywordMapping.create("spa", "Personal Care"),
    KeywordMapping.create("haircut", "Personal Care"),
    KeywordMapping.create("beauty products", "Personal Care"),
    KeywordMapping.create("cosmetics", "Personal Care"),
    KeywordMapping.create("grooming", "Personal Care"),
    KeywordMapping.create("barber", "Personal Care"),
    KeywordMapping.create("massage", "Personal Care"),

    // 🏋️ Fitness & Wellness (New Category - keywords added)
    KeywordMapping.create("gym", "Fitness & Wellness"),
    KeywordMapping.create("cult.fit", "Fitness & Wellness"),
    KeywordMapping.create("yoga", "Fitness & Wellness"),
    KeywordMapping.create("sports", "Fitness & Wellness"),
    KeywordMapping.create("fitness class", "Fitness & Wellness"),
    KeywordMapping.create("trainer", "Fitness & Wellness"),
    KeywordMapping.create("membership gym", "Fitness & Wellness"),
    KeywordMapping.create("zumba", "Fitness & Wellness"),
    KeywordMapping.create("pilates", "Fitness & Wellness"),

    // 🔧 Home Services (New Category - keywords added)
    KeywordMapping.create("repair", "Home Services"),
    KeywordMapping.create("plumbing", "Home Services"),
    KeywordMapping.create("electr", "Home Services"), // "electrician" truncated
    KeywordMapping.create("urban company", "Home Services"),
    KeywordMapping.create("house cleaning", "Home Services"),
    KeywordMapping.create("appliance service", "Home Services"),
    KeywordMapping.create("maid", "Home Services"),
    KeywordMapping.create("pest control", "Home Services"),
    KeywordMapping.create("carpenter", "Home Services"),
    KeywordMapping.create("ac service", "Home Services"),
    KeywordMapping.create("laundry", "Home Services"),

    // 🎁 Gifts (New Category - previously just keywords)
    KeywordMapping.create("gifts", "Gifts"),
    KeywordMapping.create("present", "Gifts"),
    KeywordMapping.create("birthday gift", "Gifts"),
    KeywordMapping.create("anniversary gift", "Gifts"),
    KeywordMapping.create("festival gift", "Gifts"),

    // 💝 Donations & Charity (Corrected category name)
    KeywordMapping.create("donation", "Donations & Charity"),
    KeywordMapping.create("charity", "Donations & Charity"),
    KeywordMapping.create("ngo", "Donations & Charity"),
    KeywordMapping.create("fundraiser", "Donations & Charity"),
    KeywordMapping.create("temple donation", "Donations & Charity"),
    KeywordMapping.create("swachh bharat", "Donations & Charity"),

    // 💼 Work Related (New Category - previously just "Work")
    KeywordMapping.create("office supplies", "Work Related"),
    KeywordMapping.create("business lunch", "Work Related"), // Could be business expenses too
    KeywordMapping.create("work travel", "Work Related"),
    KeywordMapping.create("conveyance", "Work Related"),
    KeywordMapping.create("client meeting", "Work Related"),
    KeywordMapping.create("freelance expense", "Work Related"),
    KeywordMapping.create("co-working", "Work Related"),
    KeywordMapping.create("professional fee", "Work Related"),

    // 💼 Business Expenses (New Category)
    KeywordMapping.create("business expense", "Business Expenses"),
    KeywordMapping.create("raw material", "Business Expenses"),
    KeywordMapping.create("vendor payment", "Business Expenses"),
    KeywordMapping.create("marketing", "Business Expenses"),
    KeywordMapping.create("advertising", "Business Expenses"),
    KeywordMapping.create("legal fees", "Business Expenses"),
    KeywordMapping.create("consultant fees", "Business Expenses"),
    KeywordMapping.create("office rent", "Business Expenses"),
    KeywordMapping.create("salary paid", "Business Expenses"), // For business owner paying salaries

    // ❓ Fallback
    KeywordMapping.create("other", "Uncategorized"), // Corrected category name
    KeywordMapping.create("miscellaneous", "Uncategorized"), // Corrected category name
    KeywordMapping.create("various", "Uncategorized"), // Corrected category name
    KeywordMapping.create("general", "Uncategorized"), // Corrected category name
    KeywordMapping.create("unknown", "Uncategorized"), // Corrected category name
    KeywordMapping.create("sundry", "Uncategorized") // Corrected category name
)

suspend fun seedDefaultCategoriesIfNeeded(context: Context) {
    val seeded = AppPreferences.areCategoriesSeeded(context).first()
    if (!seeded) {
        val realm = Database.db
        realm.write {
            defaultCategories.forEach {
                copyToRealm(it)
            }
        }
        AppPreferences.setCategoriesSeeded(context, true)
    }
}

suspend fun seedDefaultKeywordMappingsIfEmpty(context: Context) {
    val seeded = AppPreferences.areKeywordMappingsSeeded(context).first()
    if (!seeded) {
        val realm = Database.db
        val existing = realm.query(KeywordMapping::class).find()
        if (existing.isEmpty()) {
            realm.writeBlocking {
                defaultMappings.forEach {
                    copyToRealm(it)
                }
            }
            AppPreferences.setKeywordMappingsSeeded(context, true)
        }
    }
}

