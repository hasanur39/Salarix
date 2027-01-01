package com.example.ui.strings

import androidx.compose.runtime.Immutable
import com.example.domain.FinanceCalculator
import com.example.domain.model.FixedExpenseKey

@Immutable
class AppStrings(val isBengali: Boolean) {

    private val monthsEn = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    private val monthsBn = listOf("জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন", "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর")

    private val dowEn = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    private val dowBn = listOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহস্পতি", "শুক্র", "শনি")

    fun monthLabel(monthId: String): String {
        val parts = monthId.split("-")
        if (parts.size != 2) return monthId
        val y = parts[0]
        val mIdx = (parts[1].toIntOrNull() ?: 1).coerceIn(1, 12) - 1
        val name = if (isBengali) monthsBn[mIdx] else monthsEn[mIdx]
        val yearStr = if (isBengali) FinanceCalculator.toBanglaDigits(y) else y
        return "$name $yearStr"
    }

    fun shortMonthLabel(monthId: String): String {
        val parts = monthId.split("-")
        if (parts.size != 2) return monthId
        val mIdx = (parts[1].toIntOrNull() ?: 1).coerceIn(1, 12) - 1
        return if (isBengali) monthsBn[mIdx] else monthsEn[mIdx]
    }

    fun dayOfWeek(dateStr: String): String {
        val cal = parseDateCalendar(dateStr) ?: return ""
        val idx = (cal.get(java.util.Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)
        return if (isBengali) dowBn[idx] else dowEn[idx]
    }

    fun formatFullDate(dateStr: String): String {
        val parts = dateStr.split("-")
        if (parts.size != 3) return dateStr
        val d = parts[2].toIntOrNull() ?: 1
        val mIdx = (parts[1].toIntOrNull() ?: 1).coerceIn(1, 12) - 1
        val y = parts[0]
        val dStr = if (isBengali) FinanceCalculator.toBanglaDigits(d.toString()) else d.toString()
        val yStr = if (isBengali) FinanceCalculator.toBanglaDigits(y) else y
        val mStr = if (isBengali) monthsBn[mIdx] else monthsEn[mIdx]
        val dw = dayOfWeek(dateStr)
        return "$dw, $dStr $mStr $yStr"
    }

    fun formatShortDate(dateStr: String): String {
        val parts = dateStr.split("-")
        if (parts.size != 3) return dateStr
        val d = parts[2].toIntOrNull() ?: 1
        val mIdx = (parts[1].toIntOrNull() ?: 1).coerceIn(1, 12) - 1
        val y = parts[0]
        val dStr = if (isBengali) FinanceCalculator.toBanglaDigits(d.toString()) else d.toString()
        val yStr = if (isBengali) FinanceCalculator.toBanglaDigits(y) else y
        val mStr = if (isBengali) monthsBn[mIdx] else monthsEn[mIdx]
        return "$dStr $mStr $yStr"
    }

    fun dayNumber(dateStr: String): String {
        val d = dateStr.split("-").getOrNull(2)?.toIntOrNull()?.toString() ?: ""
        return if (isBengali) FinanceCalculator.toBanglaDigits(d) else d
    }

    private fun parseDateCalendar(dateStr: String): java.util.Calendar? {
        val p = dateStr.split("-")
        if (p.size != 3) return null
        val y = p[0].toIntOrNull() ?: return null
        val m = p[1].toIntOrNull() ?: return null
        val d = p[2].toIntOrNull() ?: return null
        if (m !in 1..12 || d !in 1..31) return null
        return java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(y, m - 1, d)
        }
    }

    fun hoursUnit(h: Double): String {
        val num = FinanceCalculator.formatNumber(h, isBengali, 1)
        return if (isBengali) "${num}ঘ" else "${num}h"
    }

    fun fixedExpenseName(key: FixedExpenseKey): String = when (key) {
        FixedExpenseKey.RENT -> if (isBengali) "বাড়ি ভাড়া" else "House rent"
        FixedExpenseKey.WIFE -> if (isBengali) "পরিবারের সদস্যদের খরচ" else "Family members expenses"
        FixedExpenseKey.ELECTRICITY -> if (isBengali) "বিদ্যুৎ বিল" else "Electricity bill"
        FixedExpenseKey.GAS -> if (isBengali) "গ্যাস বিল" else "Gas bill"
        FixedExpenseKey.INTERNET -> if (isBengali) "ইন্টারনেট বিল" else "Internet bill"
        FixedExpenseKey.FOOD -> if (isBengali) "খাবার ও বাজার" else "Foods & grocery"
        FixedExpenseKey.MEDICAL -> if (isBengali) "চিকিৎসা খরচ" else "Medical bills"
        FixedExpenseKey.SHOPPING -> if (isBengali) "কেনাকাটা" else "Shopping"
    }

    val appTitle get() = if (isBengali) "স্যালারিক্স" else "Salarix"
    val appSubtitle get() = if (isBengali) "বেতন, ওটি ও খরচের হিসাব" else "Salary, OT & expense tracker"
    val langToggleLabel get() = if (isBengali) "EN" else "বাংলা"

    // Navigation
    val navOverview get() = if (isBengali) "হোম" else "Home"
    val navOt get() = if (isBengali) "ওটি" else "OT"
    val navLoans get() = if (isBengali) "ঋণ" else "Loans"
    val navMonths get() = if (isBengali) "বেতন" else "Salary"
    val navExpenses get() = if (isBengali) "খরচ" else "Expenses"
    val navReports get() = if (isBengali) "রিপোর্ট" else "Reports"

    // Onboarding
    val welcome get() = if (isBengali) "স্বাগতম" else "Welcome"
    val welcomeHero get() = if (isBengali) "আপনার বেতন, ওটি ও খরচ এক জায়গায়" else "Your pay, OT and expenses in one place"
    val localDataPill get() = if (isBengali) "এনক্রিপ্টেড ডেটা শুধু এই ফোনেই থাকে" else "Encrypted data stays on this phone"
    val aboutYou get() = if (isBengali) "আপনার তথ্য" else "About you"
    val yourName get() = if (isBengali) "আপনার নাম" else "Your name"
    val companyOptional get() = if (isBengali) "কারখানা / কোম্পানি (ঐচ্ছিক)" else "Factory / company (optional)"
    val sectionOptional get() = if (isBengali) "সেকশন / পদবি (ঐচ্ছিক)" else "Section / designation (optional)"
    val idOptional get() = if (isBengali) "কর্মী আইডি (ঐচ্ছিক)" else "Employee ID (optional)"
    val monthlySalaryLater get() = if (isBengali) "মাসিক বেতন (পরে বদলানো যাবে)" else "Monthly salary (you can change later)"
    val onboardingBackupDesc get() = if (isBengali) "আগের ব্যাকআপ থাকলে নিচে রিস্টোর করুন—আপনার প্রোফাইল, বেতন, ওটি, ঋণ ও খরচ সব সাথে সাথে ফিরে আসবে।" else "Have a backup? Restore it here to fill back your profile, salary, OT, loans and expenses right away."
    val getStarted get() = if (isBengali) "শুরু করুন" else "Get started"

    // Profile & Setup Menu Dialogs
    val profile get() = if (isBengali) "প্রোফাইল" else "Profile"
    val profileSetup get() = if (isBengali) "প্রোফাইল সেটআপ" else "Profile setup"
    val otSetup get() = if (isBengali) "ওটি সেটআপ" else "OT setup"
    val loanSetup get() = if (isBengali) "ঋণ সেটআপ" else "Loan setup"
    val expensesSetup get() = if (isBengali) "বেতন ও খরচ" else "Salary & expenses"
    val openOtPage get() = if (isBengali) "ওটি পেজ খুলুন" else "Open OT page"
    val openLoansPage get() = if (isBengali) "ঋণ পেজ খুলুন" else "Open loans page"
    val save get() = if (isBengali) "সেভ করুন" else "Save"
    val done get() = if (isBengali) "সম্পন্ন" else "Done"

    // Overview
    val totalSavedTracked get() = if (isBengali) "মোট সঞ্চয় · হিসাবকৃত মাস" else "Total saved · tracked months"
    fun monthsTrackedPill(tracked: Int, total: Int): String {
        val tr = if (isBengali) FinanceCalculator.toBanglaDigits(tracked.toString()) else tracked.toString()
        val tot = if (isBengali) FinanceCalculator.toBanglaDigits(total.toString()) else total.toString()
        return if (isBengali) "$tot মাসের মধ্যে $tr মাসের হিসাব হয়েছে" else "$tr of $tot months tracked"
    }
    val income get() = if (isBengali) "আয়" else "Income"
    val expenses get() = if (isBengali) "খরচ" else "Expenses"
    val otTotal get() = if (isBengali) "ওটি মোট" else "OT total"
    val otPay get() = if (isBengali) "ওটি বেতন" else "OT pay"
    val waitingToBePaid get() = if (isBengali) "পাওনা আছে" else "Waiting to be paid"
    fun workPayIn(srcMonth: String, payMonth: String): String =
        if (isBengali) "${monthLabel(srcMonth)} এর কাজ · ${monthLabel(payMonth)} এ পাবেন"
        else "${monthLabel(srcMonth)} work · pay in ${monthLabel(payMonth)}"
    val cashInHand get() = if (isBengali) "হাতে নগদ" else "Cash in hand"
    fun leftAtMonthEndNote(mId: String, nextMId: String?): String =
        if (isBengali) {
            "${monthLabel(mId)} · মাস শেষে অবশিষ্ট" + (nextMId?.let { " → পরের মাসে যাবে: ${monthLabel(it)}" } ?: "")
        } else {
            "${monthLabel(mId)} · left at month end" + (nextMId?.let { " → carried to ${monthLabel(it)}" } ?: "")
        }
    val otAccount get() = if (isBengali) "ওটি হিসাব" else "OT account"
    val open get() = if (isBengali) "খুলুন" else "Open"
    val totalOt get() = if (isBengali) "মোট ওটি" else "Total OT"
    val hours get() = if (isBengali) "ঘণ্টা" else "Hours"
    val daysLogged get() = if (isBengali) "দিন লেখা" else "Days logged"
    val loans get() = if (isBengali) "ঋণ" else "Loans"
    val youOwe get() = if (isBengali) "আপনার দেনা" else "You owe"
    val youWillGet get() = if (isBengali) "আপনি পাবেন" else "You will get"
    val net get() = if (isBengali) "নিট" else "Net"
    val incomeVsExpenses get() = if (isBengali) "আয় বনাম খরচ" else "Income vs expenses"
    val whereMoneyGoes get() = if (isBengali) "টাকা কোথায় যায়" else "Where the money goes"
    val spent get() = if (isBengali) "খরচ হয়েছে" else "spent"
    val miscellaneous get() = if (isBengali) "বিবিধ" else "Miscellaneous"
    val insights get() = if (isBengali) "বিশ্লেষণ" else "Insights"
    val monthlyTable get() = if (isBengali) "মাসিক তালিকা" else "Monthly table"
    val month get() = if (isBengali) "মাস" else "Month"
    val inHand get() = if (isBengali) "হাতে" else "In hand"
    val salarySetup get() = if (isBengali) "বেতন সেটআপ" else "Salary setup"
    val basicSalary get() = if (isBengali) "মূল বেতন" else "Basic salary"
    val houseAllowance get() = if (isBengali) "বাড়ি ভাড়া ভাতা" else "House rent allowance"
    val medAllowance get() = if (isBengali) "চিকিৎসা ভাতা" else "Medical allowance"
    val travelAllowance get() = if (isBengali) "যাতায়াত ভাতা" else "Travel allowance"
    val foodAllowance get() = if (isBengali) "খাবার ভাতা" else "Food allowance"
    val otRatePerHour get() = if (isBengali) "প্রতি ঘণ্টা ওটি রেট" else "OT rate per hour"
    val defaultTiffinBill get() = if (isBengali) "ডিফল্ট টিফিন বিল" else "Default tiffin bill"
    val tiffinAfterLabel get() = if (isBengali) "মোট ডিউটি এতো ঘণ্টা হলে টিফিন" else "Tiffin when total duty reaches (hours)"
    val defaultNightBill get() = if (isBengali) "ডিফল্ট নাইট বিল" else "Default night bill"
    val dutyStartTime get() = if (isBengali) "ডিউটি শুরুর সময়" else "Duty start time"
    val dutyEndTime get() = if (isBengali) "ডিউটি শেষের সময়" else "Duty end time"
    val otStartsAfter get() = if (isBengali) "এরপর থেকে ওটি শুরু" else "OT starts after this"
    val salaryIsPaid get() = if (isBengali) "বেতন দেওয়া হয়" else "Salary is paid"
    val salaryLagDesc get() = if (isBengali) "এক মাসের বেতন, ওটি ও বিল একসাথে আসে" else "OT, bills and pay of a month come together"
    val nextMonth get() = if (isBengali) "পরের মাসে" else "Next month"
    val sameMonth get() = if (isBengali) "একই মাসে" else "Same month"
    val countLoansLabel get() = if (isBengali) "ঋণের টাকা মাসিক ব্যালেন্সে ধরুন" else "Count loan money in monthly balance"
    val countLoansDesc get() = if (isBengali) "ঋণ নেওয়া, শোধ করা বা দেওয়া টাকা যে মাসে হয় সে মাসে যোগ বা বাদ হয়" else "Loans you take, repay or give are added or deducted in the month they happen"
    val carryOverLabel get() = if (isBengali) "অবশিষ্ট টাকা পরের মাসে নিন" else "Carry leftover money to next month"
    val carryOverDesc get() = if (isBengali) "মাস শেষে যা বাকি থাকে তা পরের মাসে হাতে নগদ হিসেবে যোগ হয়" else "What is left at month end is added next month as cash in hand"
    val yes get() = if (isBengali) "হ্যাঁ" else "Yes"
    val no get() = if (isBengali) "না" else "No"
    val addMonth get() = if (isBengali) "মাস যোগ করুন" else "Add a month"
    val yourData get() = if (isBengali) "আপনার ডেটা ও নিরাপত্তা" else "Your data & security"
    val yourDataDesc get() = if (isBengali) "সব তথ্য SQLCipher এনক্রিপ্টেড Room ডেটাবেজে শুধু এই ফোনেই থাকে। কিছুই ইন্টারনেটে পাঠানো হয় না।" else "All records are stored offline in an encrypted Room database on this device only. Nothing is uploaded."
    val backupJson get() = if (isBengali) "ব্যাকআপ (.json)" else "Backup (.json)"
    val restoreFile get() = if (isBengali) "ফাইল রিস্টোর" else "Restore file"
    val restoreTextTitle get() = if (isBengali) "পেস্ট করা লেখা থেকে রিস্টোর" else "Restore from pasted text"
    val pasteBackupHint get() = if (isBengali) "ব্যাকআপের লেখা এখানে পেস্ট করুন" else "Paste backup JSON here"
    val restore get() = if (isBengali) "রিস্টোর" else "Restore"
    val exportCsv get() = if (isBengali) "CSV এক্সপোর্ট" else "Export CSV"
    val resetData get() = if (isBengali) "ডেটা রিসেট" else "Reset data"
    val resetConfirm get() = if (isBengali) "এই ফোনের সব ডেটা মুছে নতুন করে শুরু করবেন?" else "Erase all data on this phone and start fresh?"
    val restoreConfirm get() = if (isBengali) "এই ফোনের ডেটা এই ব্যাকআপ দিয়ে বদলাবেন?" else "Replace the data on this phone with this backup?"
    val cancel get() = if (isBengali) "বাতিল" else "Cancel"
    val invalidBackupMsg get() = if (isBengali) "এটি সঠিক ব্যাকআপ ফাইল নয়।" else "This file is not a valid backup."
    val backupSavedMsg get() = if (isBengali) "ব্যাকআপ সেভ হয়েছে।" else "Backup saved."
    val csvSavedMsg get() = if (isBengali) "CSV ফাইল সেভ হয়েছে।" else "CSV exported."
    val restoreSuccessMsg get() = if (isBengali) "ব্যাকআপ সফলভাবে রিস্টোর হয়েছে।" else "Backup restored successfully."
    val noExpensesNote get() = if (isBengali) "যেসব মাসে খরচ লেখা হয়নি, সেগুলো সঞ্চয়ের যোগফলে ধরা হয়নি, তাই হিসাব সঠিক থাকে।" else "Months with no expenses entered are left out of savings totals, so numbers stay honest."

    // Month Screen
    val monthlySurplus get() = if (isBengali) "মাসিক উদ্বৃত্ত" else "Monthly surplus"
    val healthySurplus get() = if (isBengali) "ভালো উদ্বৃত্ত" else "Healthy surplus"
    val deficit get() = if (isBengali) "ঘাটতি" else "Deficit"
    val addLastMonthPay get() = if (isBengali) "আগের মাসের বেতন যোগ করুন" else "Add last month pay"
    val noExpensesYet get() = if (isBengali) "এখনো খরচ নেই" else "No expenses yet"
    val earningsAndOt get() = if (isBengali) "আয় ও ওভারটাইম" else "Earnings & overtime"
    val overtime get() = if (isBengali) "ওভারটাইম" else "Overtime"
    val overtimeHours get() = if (isBengali) "ওভারটাইম ঘণ্টা" else "Overtime hours"
    val fromDailyOtLog get() = if (isBengali) "দৈনিক ওটি লগ থেকে" else "From daily OT log"
    val attendanceBonus get() = if (isBengali) "হাজিরা বোনাস" else "Attendance bonus"
    val tiffinAllowance get() = if (isBengali) "টিফিন বিল" else "Tiffin bill"
    val absentDays get() = if (isBengali) "অনুপস্থিত দিন" else "Absent days"
    val payReceivedMonth get() = if (isBengali) "এই মাসে পাওয়া বেতন" else "Pay received this month"
    val autoFromLastMonthHint get() = if (isBengali) "আগের মাস থেকে নিজে বসে। বদলাতে লিখুন, অটোতে ফিরতে ↺ চাপুন।" else "Auto from last month. Type to change, ↺ to use auto."
    val cashInHandLastMonth get() = if (isBengali) "আগের মাস থেকে হাতে নগদ" else "Cash in hand from last month"
    val fixedExpenses get() = if (isBengali) "নির্ধারিত খরচ" else "Fixed expenses"
    val addItem get() = if (isBengali) "আইটেম যোগ করুন" else "Add item"
    val noItemsYet get() = if (isBengali) "এখনো কিছু নেই।" else "No items yet."
    val item get() = if (isBengali) "আইটেম" else "Item"
    val note get() = if (isBengali) "নোট" else "Note"
    val noteOptional get() = if (isBengali) "নোট (ঐচ্ছিক)" else "Note (optional)"

    // OT Screen
    val addOtEntry get() = if (isBengali) "নতুন ওটি যোগ করুন" else "Add OT entry"
    val editOtEntry get() = if (isBengali) "ওটি সম্পাদনা" else "Edit OT entry"
    val date get() = if (isBengali) "তারিখ" else "Date"
    val absentThatDay get() = if (isBengali) "ঐ দিন অনুপস্থিত" else "Absent that day"
    val noOtCounted get() = if (isBengali) "কোনো ওটি ধরা হবে না" else "No OT is counted"
    val otHours get() = if (isBengali) "ওটি ঘণ্টা" else "OT hours"
    val leftOfficeAt get() = if (isBengali) "অফিস ছাড়ার সময়" else "Left office at"
    val fillsOtHours get() = if (isBengali) "ঐচ্ছিক · ওটি ঘণ্টা নিজে বসবে" else "Optional · fills OT hours"
    val nightOtThatDay get() = if (isBengali) "ঐ দিন নাইট ওটি" else "Night OT that day"
    val pastMidnightNote get() = if (isBengali) "মধ্যরাতের পরের ঘণ্টাও এই তারিখেই ধরা হয়" else "Past-midnight hours stay on this date"
    val nightOtHours get() = if (isBengali) "নাইট ওটি ঘণ্টা" else "Night OT hours"
    val separateFromDayOt get() = if (isBengali) "দিনের ওটি থেকে আলাদা" else "Separate from day OT"
    val workedUntil get() = if (isBengali) "কখন পর্যন্ত কাজ" else "Worked until"
    val fillsNightHours get() = if (isBengali) "পরদিন সকাল · নাইট ঘণ্টা নিজে বসবে" else "Next morning · fills night hours"
    val nightBill get() = if (isBengali) "নাইট বিল" else "Night bill"
    val tiffinBill get() = if (isBengali) "টিফিন বিল" else "Tiffin bill"
    val saveChanges get() = if (isBengali) "পরিবর্তন সেভ করুন" else "Save changes"
    val filterSearch get() = if (isBengali) "ফিল্টার ও খোঁজ" else "Filter & search"
    val from get() = if (isBengali) "থেকে" else "From"
    val to get() = if (isBengali) "পর্যন্ত" else "To"
    val thisMonth get() = if (isBengali) "এই মাস" else "This month"
    val sevenDays get() = if (isBengali) "৭ দিন" else "7 days"
    val thirtyDays get() = if (isBengali) "৩০ দিন" else "30 days"
    val all get() = if (isBengali) "সব" else "All"
    val allTime get() = if (isBengali) "সব সময়" else "All time"
    val searchOtHint get() = if (isBengali) "তারিখ বা নোট খুঁজুন" else "Search date or note"
    val nightOnly get() = if (isBengali) "শুধু নাইট" else "Night only"
    val tiffinOnly get() = if (isBengali) "শুধু টিফিন" else "Tiffin only"
    val absentOnly get() = if (isBengali) "শুধু অনুপস্থিত" else "Absent only"
    val smartSummary get() = if (isBengali) "স্মার্ট সারসংক্ষেপ" else "Smart summary"
    val avgPerDay get() = if (isBengali) "গড় প্রতিদিন" else "Avg per day"
    val bestDay get() = if (isBengali) "সেরা দিন" else "Best day"
    val nightDaysHours get() = if (isBengali) "নাইট দিন · ঘণ্টা" else "Night days · hours"
    val tiffinDays get() = if (isBengali) "টিফিন দিন" else "Tiffin days"
    val last7Days get() = if (isBengali) "শেষ ৭ দিন" else "Last 7 days"
    val avgEarnedDay get() = if (isBengali) "গড় আয় / দিন" else "Avg earned / day"
    val dailyHours get() = if (isBengali) "দৈনিক ঘণ্টা" else "Daily hours"
    val noTiffin get() = if (isBengali) "টিফিন নেই" else "No tiffin"
    val tiffinDay get() = if (isBengali) "টিফিন আছে" else "Tiffin day"
    val byMonth get() = if (isBengali) "মাস অনুযায়ী" else "By month"
    val entries get() = if (isBengali) "এন্ট্রি" else "Entries"
    val deleteOtConfirm get() = if (isBengali) "এই ওটি এন্ট্রি মুছবেন?" else "Delete this OT entry?"
    val enterDateAndHours get() = if (isBengali) "অনুগ্রহ করে আগে তারিখ ও ওটি ঘণ্টা দিন।" else "Please enter a date and OT hours first."
    val noOtMatch get() = if (isBengali) "এই ফিল্টারে কোনো এন্ট্রি মেলেনি।" else "No entries match this filter."
    val noOtYet get() = if (isBengali) "এখনো দৈনিক ওটি নেই। উপরে প্রথম দিনটি যোগ করুন।" else "No daily OT yet. Add your first day above."
    fun otLoggedForDate(dateLabel: String, summary: String): String =
        if (isBengali) "$dateLabel তারিখে সেভ করা আছে: $summary"
        else "Logged for $dateLabel: $summary"
    fun otReplaceWarning(dateLabel: String, summary: String): String =
        if (isBengali) "⚠️ $dateLabel তারিখে আগে থেকেই $summary আছে। সেভ করলে সেটি বদলে যাবে।"
        else "⚠️ $dateLabel already has $summary. Saving will replace it."

    // Loans Screen
    val loanAccount get() = if (isBengali) "ঋণের হিসাব · নিট অবস্থা" else "Loan account · net position"
    val openLoans get() = if (isBengali) "চলমান ঋণ" else "Open loans"
    val youWillGetMore get() = if (isBengali) "আপনি বেশি পাবেন" else "You will get more"
    val youOweMore get() = if (isBengali) "আপনার দেনা বেশি" else "You owe more"
    val even get() = if (isBengali) "সমান" else "Even"
    val allClear get() = if (isBengali) "সব পরিশোধিত" else "All clear"
    val addLoan get() = if (isBengali) "ঋণ যোগ করুন" else "Add a loan"
    val editLoan get() = if (isBengali) "ঋণ সম্পাদনা" else "Edit loan"
    val iTookLoan get() = if (isBengali) "আমি ঋণ নিয়েছি" else "I took a loan"
    val iGaveLoan get() = if (isBengali) "আমি ঋণ দিয়েছি" else "I gave a loan"
    val iTook get() = if (isBengali) "আমি নিয়েছি" else "I took"
    val iGave get() = if (isBengali) "আমি দিয়েছি" else "I gave"
    val openStatus get() = if (isBengali) "চলমান" else "Open"
    val settled get() = if (isBengali) "পরিশোধিত" else "Settled"
    val personName get() = if (isBengali) "ব্যক্তির নাম" else "Person name"
    val amount get() = if (isBengali) "পরিমাণ" else "Amount"
    val dueDateOptional get() = if (isBengali) "ফেরতের তারিখ (ঐচ্ছিক)" else "Due date (optional)"
    val instalmentOptional get() = if (isBengali) "মাসিক কিস্তি (ঐচ্ছিক)" else "Instalment per month (optional)"
    val saveLoan get() = if (isBengali) "ঋণ সেভ করুন" else "Save loan"
    val searchLoanHint get() = if (isBengali) "ব্যক্তি বা নোট খুঁজুন" else "Search person or note"
    val borrowed get() = if (isBengali) "ধার নেওয়া" else "Borrowed"
    val lent get() = if (isBengali) "ধার দেওয়া" else "Lent"
    val overdue get() = if (isBengali) "মেয়াদ পার" else "Overdue"
    val remaining get() = if (isBengali) "বাকি" else "Remaining"
    val paid get() = if (isBengali) "পরিশোধ" else "Paid"
    val due get() = if (isBengali) "ফেরত" else "Due"
    val payments get() = if (isBengali) "পেমেন্ট" else "Payments"
    val addPayment get() = if (isBengali) "পেমেন্ট যোগ" else "Add payment"
    val fullRemaining get() = if (isBengali) "পুরো বাকি" else "Full remaining"
    val savePayment get() = if (isBengali) "পেমেন্ট সেভ" else "Save payment"
    val activeLoansTitle get() = if (isBengali) "চলমান ঋণসমূহ" else "Active loans"
    val noOpenLoansTitle get() = if (isBengali) "কোনো বাকি ঋণ নেই" else "No open loans"
    val noOpenLoansDesc get() = if (isBengali) "সব ঋণ পরিশোধিত হয়েছে। নিচে নতুন ঋণ যোগ করতে পারেন।" else "All settled! Add a new loan below anytime."
    val youOweBadge get() = if (isBengali) "আপনার দেনা" else "You owe"
    val owesYouBadge get() = if (isBengali) "আপনি পাবেন" else "Owes you"
    val repayAction get() = if (isBengali) "পরিশোধ" else "Repay"
    val gotPaidAction get() = if (isBengali) "ফেরত পেয়েছি" else "Got paid"
    val markRepaidAction get() = if (isBengali) "পুরো শোধ" else "Mark repaid"
    val markClearedAction get() = if (isBengali) "ক্লিয়ার" else "Clear"
    val repayLoanTitle get() = if (isBengali) "ঋণ পরিশোধ করুন" else "Repay loan"
    val recordReceivedTitle get() = if (isBengali) "ফেরত পাওয়া টাকা যোগ করুন" else "Record paid back"
    val saveRepayment get() = if (isBengali) "পরিশোধ সেভ করুন" else "Save repayment"
    val saveReceived get() = if (isBengali) "প্রাপ্তি সেভ করুন" else "Save received"
    val fillFullRemaining get() = if (isBengali) "পুরো বাকি বসান" else "Fill full remaining"
    val repaymentSavedMsg get() = if (isBengali) "পরিশোধের হিসাব সেভ হয়েছে।" else "Repayment saved."
    val receivedSavedMsg get() = if (isBengali) "ফেরত পাওয়া টাকা সেভ হয়েছে।" else "Payment received saved."
    val loanClearedMsg get() = if (isBengali) "ঋণ পরিশোধিত হিসেবে ক্লিয়ার করা হয়েছে।" else "Loan marked as cleared."
    val paidInFullNote get() = if (isBengali) "পুরো পরিশোধ" else "Cleared in full"
    val paymentNoteHint get() = if (isBengali) "নোট (যেমন: ক্যাশ, বিকাশ, ব্যাংক)" else "Note (e.g. Cash, bKash, Bank)"
    val editPaymentTitle get() = if (isBengali) "পেমেন্ট সম্পাদনা করুন" else "Edit payment"
    val updatePayment get() = if (isBengali) "আপডেট সেভ করুন" else "Save changes"
    val paymentUpdatedMsg get() = if (isBengali) "পেমেন্ট আপডেট হয়েছে।" else "Payment updated."
    val paymentHistoryTitle get() = if (isBengali) "ভাঙা পেমেন্টের হিসাব" else "Payment breakdown"
    val settledLoansTitle get() = if (isBengali) "পরিশোধিত ঋণসমূহ" else "Settled loans"
    val noPaymentsYet get() = if (isBengali) "এখনো কোনো পেমেন্ট যোগ হয়নি" else "No payments recorded yet"
    val showPaymentsHint get() = if (isBengali) "দেখুন" else "Show"
    val hidePaymentsHint get() = if (isBengali) "লুকান" else "Hide"
    val takenOnLabel get() = if (isBengali) "নেওয়ার তারিখ" else "Taken on"
    val lentOnLabel get() = if (isBengali) "দেওয়ার তারিখ" else "Lent on"
    fun paymentCountLabel(count: Int, isBorrowed: Boolean): String =
        if (isBengali) {
            val d = com.example.domain.FinanceCalculator.toBanglaDigits(count.toString())
            if (isBorrowed) "${d}টি পরিশোধ" else "${d}টি প্রাপ্তি"
        } else {
            val word = if (count == 1) "payment" else "payments"
            "$count $word"
        }
    fun confirmMarkRepaidMsg(person: String, amount: String): String =
        if (isBengali) "$person-এর বাকি $amount পুরো পরিশোধ হিসেবে ক্লিয়ার করবেন?"
        else "Mark the remaining $amount to $person as fully repaid?"
    fun confirmMarkPaidBackMsg(person: String, amount: String): String =
        if (isBengali) "$person বাকি $amount ফেরত দিয়েছেন হিসেবে ক্লিয়ার করবেন?"
        else "Mark the remaining $amount from $person as paid back & clear?"
    val edit get() = if (isBengali) "সম্পাদনা" else "Edit"
    val loanCashByMonth get() = if (isBengali) "মাস অনুযায়ী ঋণের নগদ" else "Loan cash by month"
    val cashIn get() = if (isBengali) "আসা" else "In"
    val cashOut get() = if (isBengali) "যাওয়া" else "Out"
    val howCounted get() = if (isBengali) "কীভাবে হিসাব হয়" else "How it is counted"
    val deleteLoanConfirm get() = if (isBengali) "এই ঋণ ও এর সব পেমেন্ট মুছবেন?" else "Delete this loan and all its payments?"
    val deletePaymentConfirm get() = if (isBengali) "এই পেমেন্ট মুছবেন?" else "Delete this payment?"
    val enterPersonAmount get() = if (isBengali) "ব্যক্তির নাম ও ঋণের পরিমাণ দিন।" else "Enter the person and a loan amount."
    val enterPaymentAmount get() = if (isBengali) "পেমেন্টের পরিমাণ দিন।" else "Enter a payment amount."
    val clampedPaymentMsg get() = if (isBengali) "বাকির চেয়ে বেশি। বাকি পরিমাণে কমানো হয়েছে।" else "More than the remaining. Reduced to the remaining balance."
    val noLoansYet get() = if (isBengali) "এখনো কোনো ঋণ নেই। উপরে যোগ করুন।" else "No loans yet. Add one above."
    val noLoansMatch get() = if (isBengali) "এই ফিল্টারে কোনো ঋণ মেলেনি।" else "No loans match this filter."

    // Quick Actions & Smart Advisor Features
    val quickActions get() = if (isBengali) "দ্রুত কাজ" else "Quick actions"
    val actionLogOt get() = if (isBengali) "ওটি যোগ" else "Log OT"
    val actionAddLoan get() = if (isBengali) "ঋণ যোগ" else "Add loan"
    val actionThisMonth get() = if (isBengali) "এই মাস" else "This month"
    val actionBackup get() = if (isBengali) "ব্যাকআপ" else "Backup"

    val smartAdvisor get() = if (isBengali) "স্মার্ট আর্থিক উপদেষ্টা" else "Smart financial advisor"
    val dailySafeBudget get() = if (isBengali) "দৈনিক নিরাপদ খরচ" else "Daily safe budget"
    fun daysLeftLabel(days: Int): String {
        val d = if (isBengali) FinanceCalculator.toBanglaDigits(days.toString()) else days.toString()
        return if (isBengali) "$d দিন বাকি" else "$d days left"
    }
    val savingsRateLabel get() = if (isBengali) "সঞ্চয় হার" else "Savings rate"
    val hourlyValueLabel get() = if (isBengali) "ঘণ্টা প্রতি আয়" else "Hourly value"
    val regularHourly get() = if (isBengali) "নিয়মিত" else "Regular"
    val otHourly get() = if (isBengali) "ওটি রেট" else "OT rate"

    fun healthGrade(ratePct: Double?): String = when {
        ratePct == null -> if (isBengali) "তথ্য দিন" else "Track expenses"
        ratePct >= 30.0 -> if (isBengali) "অসাধারণ" else "Excellent"
        ratePct >= 15.0 -> if (isBengali) "সুস্থ" else "Healthy"
        ratePct >= 0.0 -> if (isBengali) "সুষম" else "Balanced"
        else -> if (isBengali) "ঘাটতি" else "Tight"
    }

    val topSpendCategory get() = if (isBengali) "সর্বোচ্চ খরচ" else "Top expense"
    val vsLastMonth get() = if (isBengali) "আগের মাসের চেয়ে" else "vs last month"
    val quickPresets get() = if (isBengali) "দ্রুত প্রিসেট" else "Quick presets"
    val presetNight4h get() = if (isBengali) "নাইট +৪ঘ" else "Night +4h"

    val dueAlertsTitle get() = if (isBengali) "জরুরি ঋণের সতর্কতা" else "Urgent loan alerts"
    fun dueInDaysLabel(days: Int): String = when {
        days < 0 -> {
            val d = if (isBengali) FinanceCalculator.toBanglaDigits((-days).toString()) else (-days).toString()
            if (isBengali) "$d দিন মেয়াদ পার" else "${d}d overdue"
        }
        days == 0 -> if (isBengali) "আজই শেষ দিন" else "Due today"
        else -> {
            val d = if (isBengali) FinanceCalculator.toBanglaDigits(days.toString()) else days.toString()
            if (isBengali) "$d দিন বাকি" else "Due in ${d}d"
        }
    }
    fun estMonthsLeftLabel(months: Int): String {
        val m = if (isBengali) FinanceCalculator.toBanglaDigits(months.toString()) else months.toString()
        return if (isBengali) "~$m মাস বাকি" else "~${m} mo left"
    }

    // App Updates
    val appUpdates get() = if (isBengali) "অ্যাপ আপডেট" else "App updates"
    val checkForUpdates get() = if (isBengali) "আপডেট দেখুন" else "Check updates"
    val checkNow get() = if (isBengali) "এখনই দেখুন" else "Check now"
    val checkingUpdates get() = if (isBengali) "নতুন আপডেট খোঁজা হচ্ছে…" else "Checking for updates…"
    val updateAvailableTitle get() = if (isBengali) "নতুন আপডেট এসেছে" else "Update available"
    fun updateAvailableMsg(newVer: String, curVer: String): String =
        if (isBengali) "নতুন সংস্করণ $newVer পাওয়া গেছে (বর্তমান: $curVer)।"
        else "Version $newVer is ready (installed: $curVer)."
    val updateNow get() = if (isBengali) "ডাউনলোড ও আপডেট" else "Download & update"
    val installUpdateNow get() = if (isBengali) "এখনই ইনস্টল করুন" else "Install update"
    val allowInstallPermission get() = if (isBengali) "অনুমতি দিয়ে ইনস্টল করুন" else "Allow & install"
    val installPermissionHint get() = if (isBengali) "অ্যাপের ভেতর থেকে আপডেট ইনস্টল করতে Android-এর 'Install unknown apps' অনুমতি চালু করুন।" else "Allow 'Install unknown apps' so Salarix can open Android's update popup."
    val downloadingUpdate get() = if (isBengali) "আপডেট ডাউনলোড হচ্ছে…" else "Downloading update…"
    val cancelDownload get() = if (isBengali) "বাতিল" else "Cancel"
    val retryDownload get() = if (isBengali) "আবার চেষ্টা করুন" else "Retry"
    val openReleasePage get() = if (isBengali) "ব্রাউজারে রিলিজ খুলুন" else "Open in browser"
    val updateLater get() = if (isBengali) "পরে" else "Later"
    val skipThisVersion get() = if (isBengali) "এই সংস্করণ বাদ দিন" else "Skip version"
    fun installedVersionLabel(ver: String): String =
        if (isBengali) "ইনস্টল করা সংস্করণ: v$ver" else "Installed version: v$ver"
    fun autoCheckScheduleNote(lastCheckedText: String): String =
        if (isBengali) "প্রতি ২৪ ঘণ্টায় অটো-চেক হয় · শেষ চেক: $lastCheckedText"
        else "Auto-checks every 24h · Last checked: $lastCheckedText"
    val lastCheckedNever get() = if (isBengali) "এখনও হয়নি" else "Never"
    val lastCheckedJustNow get() = if (isBengali) "এইমাত্র" else "Just now"
    val githubRepoLabel get() = if (isBengali) "গিটহাব রিপোজিটরি (owner/repo বা লিংক)" else "GitHub repository (owner/repo or URL)"
    val githubRepoHint get() = if (isBengali) "যেমন: username/Salarix" else "e.g. username/Salarix"
    val saveAndCheck get() = if (isBengali) "সেভ করে দেখুন" else "Save & check"
    val upToDateMsg get() = if (isBengali) "আপনার অ্যাপটি সর্বশেষ সংস্করণে আছে।" else "You are on the latest version."
    val needsRepoSetupMsg get() = if (isBengali) "আপডেট খুঁজতে আপনার গিটহাব রিপোজিটরি যোগ করুন।" else "Add your GitHub repository to check for updates."
    val updateKeepDataNote get() = if (isBengali) "ডাউনলোড শেষে Android-এর Update চাপলেই সব ডেটা ঠিক রেখে আপডেট হয়ে যাবে—আনইনস্টল লাগবে না। পুরনো সিগনেচার কনফ্লিক্ট হলে আগে Backup (.json) সেভ করে নিন।" else "After download, tap Update on Android's popup—no uninstall needed and all data stays safe. If an old build has a signature conflict, save a Backup (.json) first."
    val updateInvalidRepoMsg get() = if (isBengali) "সঠিক গিটহাব রিপো (owner/repo) দিন।" else "Enter a valid GitHub repo (owner/repo)."
    val updateNotFoundMsg get() = if (isBengali) "রিপো বা কোনো পাবলিশ করা রিলিজ পাওয়া যায়নি।" else "Repository or published release not found."
    val updateNetworkErrorMsg get() = if (isBengali) "ইন্টারনেট সংযোগ নেই বা সার্ভার পাওয়া যাচ্ছে না।" else "No internet connection or update server unreachable."
    val updateRateLimitMsg get() = if (isBengali) "সাময়িকভাবে সীমা পূর্ণ হয়েছে, একটু পরে আবার চেষ্টা করুন।" else "Temporarily rate-limited. Try again in a moment."
    val updateDownloadFailedMsg get() = if (isBengali) "ডাউনলোড ব্যর্থ হয়েছে। আবার চেষ্টা করুন অথবা ব্রাউজারে খুলুন।" else "Download failed. Retry or open in browser."
    val updateInvalidApkMsg get() = if (isBengali) "ডাউনলোড করা APK ফাইলটি বৈধ নয়।" else "The downloaded APK file appears invalid."
    val updatePackageMismatchMsg get() = if (isBengali) "এই APK ফাইলটি Salarix অ্যাপের সাথে মিলছে না।" else "Downloaded APK does not match this app."
    val updateNotDirectApkMsg get() = if (isBengali) "এই রিলিজে সরাসরি APK লিংক নেই। ব্রাউজার থেকে ডাউনলোড করুন।" else "No direct APK file found in this release. Open in browser."
    val updateInstallerErrorMsg get() = if (isBengali) "Android ইনস্টলার চালু করা যায়নি। ব্রাউজার থেকে চেষ্টা করুন।" else "Could not open the Android installer. Try opening in browser."
    val updateReadyToInstallMsg get() = if (isBengali) "আপডেট ডাউনলোড সম্পন্ন হয়েছে। ইনস্টল করতে নিচে চাপুন।" else "Update downloaded and ready to install."

    // Reports & Simplified Entry Helpers
    val reportsChartsTitle get() = if (isBengali) "রিপোর্ট ও বিশ্লেষণ" else "Reports & analytics"
    val reportsChartsDesc get() = if (isBengali) "মাসিক হিসাব, দৈনিক ওটি লগ ও ঋণের ফিল্টার করা তালিকা এক জায়গায় দেখুন" else "Filtered monthly reports, daily OT logs & loan records in one clean place"
    val openReports get() = if (isBengali) "রিপোর্ট দেখুন" else "Open reports"
    val reportMonthsTab get() = if (isBengali) "বেতন" else "Salary"
    val reportOtTab get() = if (isBengali) "ওটি লগ" else "OT log"
    val reportLoansTab get() = if (isBengali) "ঋণ" else "Loans"
    val viewOtReport get() = if (isBengali) "সব ওটি এন্ট্রি ও ফিল্টার দেখুন" else "View OT entries & filters"
    val viewLoansReport get() = if (isBengali) "সব ঋণের তালিকা ও ফিল্টার দেখুন" else "View loan list & filters"
    val viewMonthlyReport get() = if (isBengali) "সব বেতন রিপোর্ট দেখুন" else "View salary reports"
    val otEntryGuide get() = if (isBengali) "তারিখ ও ঘণ্টা লিখে সেভ করুন—সব তালিকা ও চার্ট রিপোর্ট পেজে পাবেন।" else "Log today's hours here. View, filter & edit past entries in Reports."
    val loanEntryGuide get() = if (isBengali) "নতুন ঋণ এখানে যোগ করুন—উপরে থেকে সরাসরি পরিশোধ বা ক্লিয়ার করুন।" else "Add a loan below. Repay or clear open loans right above."
    val howCalculatedToggle get() = if (isBengali) "কীভাবে হিসাব হয়েছে দেখুন" else "How this is calculated"
    val otSavedMsg get() = if (isBengali) "ওটি এন্ট্রি সেভ হয়েছে।" else "OT entry saved."
    val loanSavedMsg get() = if (isBengali) "ঋণ সেভ হয়েছে।" else "Loan saved."
    val allMonths get() = if (isBengali) "সব মাস" else "All months"
    val last3Months get() = if (isBengali) "শেষ ৩ মাস" else "Last 3 mo"
    val last6Months get() = if (isBengali) "শেষ ৬ মাস" else "Last 6 mo"
    val trackedOnly get() = if (isBengali) "হিসাবকৃত" else "Tracked"
    val surplusOnly get() = if (isBengali) "বাকি আছে" else "Surplus"
    val deficitOnly get() = if (isBengali) "ঘাটতি" else "Deficit"
    val searchMonthHint get() = if (isBengali) "মাস বা নোট খুঁজুন" else "Search month or note"
    val clearFilters get() = if (isBengali) "ফিল্টার মুছুন" else "Clear filters"
    val showAll get() = if (isBengali) "সব দেখান" else "Show all"
    val noMonthsMatch get() = if (isBengali) "এই ফিল্টারে কোনো মাস মেলেনি।" else "No months match this filter."
    val earnedLabel get() = if (isBengali) "মোট বেতন" else "Total salary"
    val receivedLabel get() = if (isBengali) "হাতে পাওয়া" else "Received"
    val filtersLabel get() = if (isBengali) "ফিল্টার" else "Filters"
    val reportMonthlyCards get() = if (isBengali) "মাসিক বেতন রিপোর্ট" else "Monthly salary report"
    val colDays get() = if (isBengali) "দিন" else "Days"
    val colTotal get() = if (isBengali) "মোট" else "Total"
    val colAction get() = if (isBengali) "কাজ" else "Action"
    val colAbsentShort get() = if (isBengali) "অনুপস্থিত" else "Absent"
    val tapRowToEditHint get() = if (isBengali) "বিস্তারিত বেতন শীট বা এডিট করতে সারিতে ট্যাপ করুন" else "Tap a row to view full salary sheet or edit"
    val reportExpensesTab get() = if (isBengali) "খরচ" else "Expenses"
    val incomeAndExpenses get() = if (isBengali) "বেতন ও খরচ" else "Salary & expenses"
    val monthlyExpensesTable get() = if (isBengali) "মাসিক খরচের তালিকা" else "Monthly expenses"
    val totalExpensesLabel get() = if (isBengali) "মোট খরচ" else "Total expenses"
    val manageExpenses get() = if (isBengali) "খরচ দেখুন" else "Manage expenses"
    val viewExpensesReport get() = if (isBengali) "খরচের রিপোর্ট দেখুন" else "View expenses report"
    val backLabel get() = if (isBengali) "ফিরে যান" else "Back"
    val colCategory get() = if (isBengali) "খাত / আইটেম" else "Category / item"
    val colAmount get() = if (isBengali) "পরিমাণ" else "Amount"
    val searchExpenseHint get() = if (isBengali) "খরচ, খাত, মাস বা নোট খুঁজুন" else "Search expense, category or note"
    val noExpensesMatch get() = if (isBengali) "এই ফিল্টারে কোনো খরচ মেলেনি।" else "No expenses match this filter."
    val fixedTag get() = if (isBengali) "নির্ধারিত" else "Fixed"
    val miscTag get() = if (isBengali) "বিবিধ" else "Misc"
    val saveEarnings get() = if (isBengali) "বেতন ও ওটি সেভ করুন" else "Save salary & OT"
    val saveExpenses get() = if (isBengali) "খরচ সেভ করুন" else "Save expenses"
    val saveNote get() = if (isBengali) "নোট সেভ করুন" else "Save note"
    val saveItem get() = if (isBengali) "আইটেম সেভ করুন" else "Save item"
    val addExpenseItem get() = if (isBengali) "নতুন খরচ যোগ করুন" else "Add expense item"
    val editExpenseTitle get() = if (isBengali) "খরচ সম্পাদনা" else "Edit expense"
    val deleteMonth get() = if (isBengali) "মাস মুছুন" else "Delete month"
    fun deleteMonthConfirm(monthId: String): String =
        if (isBengali) "${monthLabel(monthId)} এবং এর সব খরচ মুছবেন?"
        else "Delete ${monthLabel(monthId)} and all its expenses?"
    val deleteExpenseConfirm get() = if (isBengali) "এই খরচটি মুছবেন?" else "Delete this expense item?"
    val enterItemAndAmount get() = if (isBengali) "অনুগ্রহ করে আইটেমের নাম ও পরিমাণ দিন।" else "Please enter an item name and amount."
    val savedMsg get() = if (isBengali) "সেভ হয়েছে।" else "Saved."
    val deletedMsg get() = if (isBengali) "মুছে ফেলা হয়েছে।" else "Deleted."
    fun spentOfIncomePct(pct: Int): String {
        val p = if (isBengali) FinanceCalculator.toBanglaDigits(pct.toString()) else pct.toString()
        return if (isBengali) "বেতনের $p% খরচ হয়েছে" else "$p% of salary spent"
    }
    fun showingCount(shown: Int, total: Int): String {
        val s = if (isBengali) FinanceCalculator.toBanglaDigits(shown.toString()) else shown.toString()
        val t = if (isBengali) FinanceCalculator.toBanglaDigits(total.toString()) else total.toString()
        return if (isBengali) "$t টির মধ্যে $s টি দেখাচ্ছে" else "Showing $s of $t"
    }

    // Simplified Monthly Salary & Direct Report labels
    fun daysCountLabel(days: Int): String {
        val d = if (isBengali) FinanceCalculator.toBanglaDigits(days.toString()) else days.toString()
        return if (isBengali) "$d দিন" else "$d days"
    }
    fun daysCountText(days: Double): String {
        val d = FinanceCalculator.formatNumber(days, isBengali, 1)
        return if (isBengali) "$d দিন" else "$d days"
    }
    val monthlySalary get() = if (isBengali) "মাসিক বেতন" else "Monthly salary"
    val totalMonthlySalary get() = if (isBengali) "মোট মাসিক বেতন" else "Total monthly salary"
    val grossAndAllowances get() = if (isBengali) "মূল বেতন ও ভাতা" else "Basic + allowances"
    val grossAndAllowancesShort get() = if (isBengali) "মূল ও ভাতা" else "Basic + allow."
    val otAndBonus get() = if (isBengali) "ওটি ও বোনাস" else "OT & bonus"
    val tiffinAndNight get() = if (isBengali) "টিফিন ও নাইট বিল" else "Tiffin & night bill"
    val absentDeduction get() = if (isBengali) "অনুপস্থিতি কর্তন" else "Absent deduction"
    val remainingBalance get() = if (isBengali) "হাতে বাকি" else "Remaining balance"
    val remainingShort get() = if (isBengali) "বাকি" else "Left"
    val salaryPayslipTitle get() = if (isBengali) "মাসিক বেতন বিবরণী" else "Monthly salary sheet"
    val salaryReportTitle get() = if (isBengali) "মাসিক বেতন রিপোর্ট" else "Monthly salary report"
    val salaryVsExpenses get() = if (isBengali) "বেতন বনাম খরচ" else "Salary vs expenses"
    val extraTiffinBonus get() = if (isBengali) "অতিরিক্ত টিফিন / বোনাস" else "Extra tiffin / bonus"
    val loansSeparateNote get() = if (isBengali) "ঋণের হিসাব আলাদা থাকে—মাসিক বেতন বা খরচের সাথে মেশে না।" else "Loans are tracked separately from your monthly salary and expenses."
    val reportsHubDesc get() = if (isBengali) "বেতন, খরচ, ওটি ও ঋণের সব রিপোর্ট এক ট্যাপে খুলুন" else "Open any report, filter or chart in one tap"
    val summaryHighlights get() = if (isBengali) "মাসিক সারসংক্ষেপ" else "Summary highlights"
    val editBasicSalaryLink get() = if (isBengali) "মূল বেতন সেটআপ" else "Salary setup"
    // Hi-Fi Telemetry & Chart labels
    val cashflowTrendTitle get() = if (isBengali) "মাসিক নগদ প্রবাহ" else "Cashflow river"
    val cashflowTapHint get() = if (isBengali) "মাস ট্যাপ করে দেখুন" else "Tap a bar to inspect"
    val basicShort get() = if (isBengali) "মূল" else "Basic"
    val allowanceShort get() = if (isBengali) "ভাতা" else "Allow."
    val otShort get() = if (isBengali) "ওটি+" else "OT+"
    val tiffinUnlocked get() = if (isBengali) "টিফিন বিল আনলক হয়েছে ✓" else "Tiffin bill unlocked ✓"
    fun tiffinProgressLabel(remainingHrs: Double): String =
        if (isBengali) "টিফিনের জন্য আরও ${hoursUnit(remainingHrs)}"
        else "${hoursUnit(remainingHrs)} more for tiffin"
    fun savedOfIncomePct(pct: Int): String {
        val p = if (isBengali) FinanceCalculator.toBanglaDigits(pct.toString()) else pct.toString()
        return if (isBengali) "বেতনের $p% সঞ্চয় হয়েছে" else "$p% of salary saved"
    }

    // Security, App Lock & Encrypted Backups
    val securityTitle get() = if (isBengali) "নিরাপত্তা ও এনক্রিপশন" else "Security & encryption"
    val securitySummaryRow get() = if (isBengali) "অ্যাপ লক, পিন ও হার্ডওয়্যার সুরক্ষা" else "App lock, PIN & hardware protection"
    val securityStatusMax get() = if (isBengali) "সর্বোচ্চ সুরক্ষা" else "Maximum"
    val securityStatusEnhanced get() = if (isBengali) "উন্নত সুরক্ষা" else "Enhanced"
    val securityStatusProtected get() = if (isBengali) "সুরক্ষিত" else "Protected"
    val appLockSection get() = if (isBengali) "অ্যাপ লক" else "App lock"
    val biometricUnlock get() = if (isBengali) "বায়োমেট্রিক আনলক" else "Biometric unlock"
    val biometricUnlockDesc get() = if (isBengali) "ফিঙ্গারপ্রিন্ট বা ফেস দিয়ে সাথে সাথে খুলুন" else "Unlock instantly with fingerprint or face"
    val biometricUnavailable get() = if (isBengali) "এই ফোনে বায়োমেট্রিক সেটআপ নেই" else "No biometric enrolled on this device"
    val pinLockTitle get() = if (isBengali) "৬ সংখ্যার পিন লক" else "6-digit PIN lock"
    val setPin get() = if (isBengali) "পিন সেট করুন" else "Set PIN"
    val changePin get() = if (isBengali) "পিন বদলান" else "Change PIN"
    val removePin get() = if (isBengali) "পিন মুছুন" else "Remove PIN"
    val enterNewPin get() = if (isBengali) "নতুন ৬ সংখ্যার পিন দিন" else "Enter a 6-digit PIN"
    val confirmNewPin get() = if (isBengali) "পিনটি আবার দিন" else "Confirm your PIN"
    val pinMismatchMsg get() = if (isBengali) "দুটি পিন এক হয়নি, আবার চেষ্টা করুন।" else "PINs do not match. Try again."
    val pinSavedMsg get() = if (isBengali) "পিন লক চালু হয়েছে।" else "PIN lock enabled."
    val pinRemovedMsg get() = if (isBengali) "পিন সরানো হয়েছে।" else "PIN removed."
    val wrongPinMsg get() = if (isBengali) "ভুল পিন।" else "Incorrect PIN."
    fun unlockWaitSeconds(sec: Long): String {
        val s = if (isBengali) FinanceCalculator.toBanglaDigits(sec.toString()) else sec.toString()
        return if (isBengali) "অনেকবার ভুল হয়েছে। $s সেকেন্ড পর চেষ্টা করুন।" else "Too many attempts. Try again in ${s}s."
    }
    val unlockPromptTitle get() = if (isBengali) "স্যালারিক্স আনলক করুন" else "Unlock Salarix"
    val unlockPromptSubtitle get() = if (isBengali) "আপনার আর্থিক তথ্য দেখতে পরিচয় নিশ্চিত করুন" else "Verify your identity to view financial data"
    val useBiometricButton get() = if (isBengali) "বায়োমেট্রিক ব্যবহার করুন" else "Use biometric"
    val autoLockTitle get() = if (isBengali) "অটো লক সময়" else "Auto-lock timer"
    fun autoLockOptionLabel(seconds: Int): String = when (seconds) {
        0 -> if (isBengali) "সাথে সাথে" else "Immediately"
        30 -> if (isBengali) "৩০ সেকেন্ড" else "30s"
        60 -> if (isBengali) "১ মিনিট" else "1m"
        else -> if (isBengali) "৫ মিনিট" else "5m"
    }
    val screenPrivacyTitle get() = if (isBengali) "স্ক্রিন প্রাইভেসি" else "Screen privacy"
    val screenPrivacyDesc get() = if (isBengali) "স্ক্রিনশট ও রিসেন্ট অ্যাপে তথ্য লুকান" else "Block screenshots & hide preview in recents"
    val hardwareKeyLabel get() = if (isBengali) "মাস্টার কি সুরক্ষা" else "Master key protection"
    val keyStrongBox get() = if (isBengali) "StrongBox হার্ডওয়্যার" else "StrongBox HSM"
    val keyTee get() = if (isBengali) "হার্ডওয়্যার TEE" else "Hardware TEE"
    val keySoftware get() = if (isBengali) "Android Keystore" else "Android Keystore"
    val dbEncryptionLabel get() = if (isBengali) "ডেটাবেজ এনক্রিপশন" else "Database encryption"
    val dbEncryptionValue get() = "SQLCipher AES-256"
    val networkSecurityLabel get() = if (isBengali) "নেটওয়ার্ক নিরাপত্তা" else "Network security"
    val networkSecurityValue get() = if (isBengali) "শুধু HTTPS" else "HTTPS-only"
    val deviceCheckLabel get() = if (isBengali) "ডিভাইস যাচাই" else "Device integrity"
    val deviceClean get() = if (isBengali) "স্বাভাবিক" else "Clean"
    val deviceAdvisory get() = if (isBengali) "সতর্কতা" else "Advisory"
    val deviceAdvisoryNote get() = if (isBengali) "রুট বা ডিবাগিং চিহ্ন দেখা গেছে। অ্যাপটি তবুও এনক্রিপ্টেড থাকবে।" else "Root or debugging indicators detected. Local data remains encrypted."
    val backupFormatTitle get() = if (isBengali) "ব্যাকআপ ফরম্যাট বেছে নিন" else "Choose backup format"
    val encryptedBackupTitle get() = if (isBengali) "পাসওয়ার্ড-এনক্রিপ্টেড (প্রস্তাবিত)" else "Encrypted backup (Recommended)"
    val encryptedBackupDesc get() = if (isBengali) "AES-256-GCM ও PBKDF2 210k দিয়ে লক করা হয়" else "Locked with AES-256-GCM & PBKDF2 210k"
    val plainBackupTitle get() = if (isBengali) "সাধারণ JSON ব্যাকআপ" else "Standard JSON backup"
    val plainBackupDesc get() = if (isBengali) "ফাইলটি অন্য কেউ খুললে পড়তে পারবে" else "Readable by anyone who opens the file"
    val backupPasswordLabel get() = if (isBengali) "ব্যাকআপ পাসওয়ার্ড (কমপক্ষে ৮ অক্ষর)" else "Backup password (8+ characters)"
    val confirmPasswordLabel get() = if (isBengali) "পাসওয়ার্ড নিশ্চিত করুন" else "Confirm password"
    val createEncryptedBackup get() = if (isBengali) "এনক্রিপ্টেড ব্যাকআপ সেভ" else "Create encrypted backup"
    val passwordMismatchMsg get() = if (isBengali) "দুটি পাসওয়ার্ড এক হয়নি।" else "Passwords do not match."
    val passwordTooShortMsg get() = if (isBengali) "পাসওয়ার্ড কমপক্ষে ৮ অক্ষরের হতে হবে।" else "Use at least 8 characters."
    val unlockBackupTitle get() = if (isBengali) "এনক্রিপ্টেড ব্যাকআপ খুলুন" else "Unlock encrypted backup"
    val unlockBackupDesc get() = if (isBengali) "ব্যাকআপটি ডিক্রিপ্ট করতে পাসওয়ার্ড দিন" else "Enter your password to decrypt this backup"
    val unlockAndRestore get() = if (isBengali) "খুলে রিস্টোর করুন" else "Decrypt & restore"
    val wrongBackupPasswordMsg get() = if (isBengali) "ভুল পাসওয়ার্ড বা ফাইলটি পরিবর্তিত হয়েছে।" else "Wrong password or backup file was altered."
    val encryptedBackupSavedMsg get() = if (isBengali) "AES-256 এনক্রিপ্টেড ব্যাকআপ সেভ হয়েছে।" else "AES-256 encrypted backup saved."
    val strengthWeak get() = if (isBengali) "দুর্বল" else "Weak"
    val strengthFair get() = if (isBengali) "মোটামুটি" else "Fair"
    val strengthStrong get() = if (isBengali) "শক্তিশালী" else "Strong"
    val strengthExcellent get() = if (isBengali) "চমৎকার" else "Excellent"

    // Hero Camp Expense Reminder Overlay
    val campReminderBn get() = "আজকের খরচ কি যোগ করেছেন?"
    val campReminderEn get() = "Did you add today's expenses?"
    val campAddExpense get() = if (isBengali) "খরচ যোগ করুন" else "Add expense"
    val campDismissDesc get() = if (isBengali) "বন্ধ করুন" else "Dismiss"

    // Theme Palette Selector
    val themeStyleLabel get() = if (isBengali) "থিমের রঙ" else "Theme color"
    val themeBurgundy get() = if (isBengali) "বার্গান্ডি" else "Burgundy"
    val themeSlateBlue get() = if (isBengali) "স্লেট ব্লু" else "Slate Blue"

    // Offline Notifications & Reminders
    val remindersTitle get() = if (isBengali) "রিমাইন্ডার ও নোটিফিকেশন" else "Reminders & notifications"
    val remindersSubtitle get() = if (isBengali) "দৈনিক ও মাসিক অফলাইন রিমাইন্ডার" else "Daily & monthly offline alerts"
    val remindersOfflineBadge get() = if (isBengali) "সম্পূর্ণ অফলাইন · ইন্টারনেট লাগে না" else "100% offline · no internet needed"
    val remindersPermissionNeeded get() = if (isBengali) "মোবাইলের নোটিফিকেশন বারে রিমাইন্ডার পেতে অনুমতি দিন।" else "Allow notifications to receive alerts in your notification bar."
    val remindersAllowBtn get() = if (isBengali) "অনুমতি দিন" else "Allow"
    val remindersOpenSettingsBtn get() = if (isBengali) "সেটিংস খুলুন" else "Settings"
    val remindersPermissionGranted get() = if (isBengali) "নোটিফিকেশন চালু আছে" else "Notifications enabled"
    val remindersPermissionDeniedMsg get() = if (isBengali) "ফোন সেটিংস থেকে নোটিফিকেশন চালু করুন।" else "Enable notifications from phone settings."
    val reminderDailyExpensesTitle get() = if (isBengali) "দৈনিক খরচ রিমাইন্ডার" else "Daily expenses reminder"
    val reminderDailyExpensesDesc get() = if (isBengali) "প্রতিদিন একবার আজকের খরচ লেখার কথা মনে করাবে" else "Reminds you once a day to log today's expenses"
    val reminderDailyOtTitle get() = if (isBengali) "দৈনিক ওটি রিমাইন্ডার" else "Daily OT reminder"
    val reminderDailyOtDesc get() = if (isBengali) "প্রতিদিন একবার আজকের ওভারটাইম লেখার কথা মনে করাবে" else "Reminds you once a day to log today's overtime"
    val reminderMonthlySalaryTitle get() = if (isBengali) "মাসিক বেতন রিভিউ" else "Monthly salary review"
    val reminderMonthlySalaryDesc get() = if (isBengali) "মাসে একবার বেতন, ওটি ও খরচের হিসাব মিলিয়ে দেখতে বলবে" else "Reminds you once a month to review salary, OT & expenses"
    val reminderTimeLabel get() = if (isBengali) "সময়" else "Time"
    val reminderDayOfMonthLabel get() = if (isBengali) "প্রতি মাসের তারিখ" else "Day of month"
    fun reminderDayBadge(day: Int): String {
        val d = if (isBengali) FinanceCalculator.toBanglaDigits(day.toString()) else day.toString()
        return if (isBengali) "${d} তারিখ" else "Day $d"
    }
    val reminderSendTestBtn get() = if (isBengali) "টেস্ট নোটিফিকেশন পাঠান" else "Send test notification"
    val reminderTestSentMsg get() = if (isBengali) "নোটিফিকেশন বারে টেস্ট রিমাইন্ডার পাঠানো হয়েছে।" else "Test notification sent to your notification bar."
    val remindersSavedMsg get() = if (isBengali) "রিমাইন্ডার সেটিংস সেভ হয়েছে।" else "Reminder settings saved."
    val remindersActiveShort get() = if (isBengali) "চালু" else "On"
    val remindersOffShort get() = if (isBengali) "বন্ধ" else "Off"

    // System notification channels & texts
    val notifChannelDailyName get() = if (isBengali) "দৈনিক রিমাইন্ডার" else "Daily reminders"
    val notifChannelDailyDesc get() = if (isBengali) "দৈনিক খরচ ও ওটি লেখার নোটিফিকেশন" else "Daily alerts for logging expenses and OT"
    val notifChannelMonthlyName get() = if (isBengali) "মাসিক বেতন রিভিউ" else "Monthly salary review"
    val notifChannelMonthlyDesc get() = if (isBengali) "মাসে একবার বেতন ও হিসাব যাচাইয়ের নোটিফিকেশন" else "Monthly reminder to review salary and bills"
    val notifDailyExpenseTitle get() = if (isBengali) "আজকের খরচ যোগ করেছেন?" else "Daily Expense Reminder"
    val notifDailyExpenseBody get() = if (isBengali) "খরচ আপডেট করতে ভুলবেন না! ট্যাপ করে আজকের খরচ লিখে রাখুন।" else "Don't forget to update today's expenses. Tap to log them now."
    val notifDailyOtTitle get() = if (isBengali) "আজকের ওটি (OT) লিখে রাখুন" else "Daily OT Reminder"
    val notifDailyOtBody get() = if (isBengali) "আজ ওভারটাইম করে থাকলে এখনই ওটি ঘণ্টা ও বিল এন্ট্রি করে দিন।" else "Worked overtime today? Tap to record your OT hours and bill."
    val notifMonthlySalaryTitle get() = if (isBengali) "মাসিক বেতন রিভিউ" else "Monthly Salary Review"
    val notifMonthlySalaryBody get() = if (isBengali) "নতুন মাস শুরু হয়েছে—আপনার বেতন, ওটি, বোনাস ও খরচ মিলিয়ে দেখুন।" else "Time for your monthly check-in! Review salary, OT, bonuses & expenses."
    val notifTestTitle get() = if (isBengali) "স্যালারিক্স টেস্ট নোটিফিকেশন" else "Salarix Test Reminder"
    val notifTestBody get() = if (isBengali) "অফলাইন নোটিফিকেশন সঠিকভাবে কাজ করছে! ইন্টারনেট ছাড়াই রিমাইন্ডার পাবেন।" else "Offline reminders are working! You'll get alerts even without internet."

    val copyrightNotice get() = "All Rights Reserved by Hasanur Rahman"
}
