package com.bachatgat.app.ui.i18n

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.bachatgat.app.data.model.AppLanguage
import com.bachatgat.app.data.model.LoanRiskLevel
import com.bachatgat.app.data.model.MemberRole
import com.bachatgat.app.data.model.OfficerRole
import com.bachatgat.app.data.model.PeriodFilter
import com.bachatgat.app.data.model.TransactionType

/**
 * Standard Maharashtra Cooperative Banking (सहकार व बँकिंग) Marathi terminology
 * for SmartBachat Plus multi-group Self-Help Group management.
 *
 * Defined as a zero-arg @Immutable class (instead of a data class with 255+ constructor
 * parameters) to stay safely within Android DEX's 255-argument invoke-range limit.
 */
@Immutable
open class AppStrings {
    open val appTitle: String = "संचय समृद्धी"
    open val appDisplayName: String = "संचय समृद्धी"
    open val organizationName: String = "संचय समृद्धी"
    open val splashMotto: String = "फक्त बचत नाही, तर गटाच्या प्रगतीची नवी दिशा."
    open val defaultGroupName: String = "बचत गट"

    // मुख्य विभाग
    open val summaryTab: String = "मुख्य पृष्ठ"
    open val transactionsTab: String = "रोजकीर्द"
    open val membersTab: String = "सभासद खाते"
    open val toolsTab: String = "अहवाल व नियम"
    open val membersNavLabel: String = "सभासद"
    open val registerNavLabel: String = "खाते वही"
    open val toolsNavLabel: String = "साधने"

    // कालावधी
    open val thisMonth: String = "चालू महिना"
    open val last3Months: String = "तिमाही"
    open val thisYear: String = "आर्थिक वर्ष"
    open val allTime: String = "आजपर्यंत"

    // आर्थिक विवरण व हिशोब संज्ञा
    open val financialSummary: String = "गटाचा हिशोब"
    open val totalCorpus: String = "गटाचा एकूण निधी"
    open val cashInHand: String = "हातातील रोख"
    open val bankBalance: String = "बँकेतील शिल्लक"
    open val outstandingLoans: String = "येणे कर्ज बाकी"
    open val monthlySavings: String = "मासिक बचत जमा"
    open val extraSavings: String = "जास्तीची बचत"
    open val savingRefunds: String = "बचत परत दिली"
    open val loansDisbursed: String = "कर्ज वाटप"
    open val loanRepayments: String = "कर्ज हप्ता वसुली"
    open val interestEarned: String = "व्याज वसुली"
    open val lateFees: String = "उशीरा दंड"
    open val bankDeposits: String = "बँकेत भरणा"
    open val bankWithdrawals: String = "बँकेतून काढले"
    open val bankLoanRepayments: String = "बँक / उसने कर्ज परतफेड"
    open val bankInterestReceived: String = "बँक व्याज मिळाले"
    open val bankInterestPaid: String = "बँक व्याज भरलेले"
    open val otherExpenses: String = "इतर खर्च"
    open val otherIncome: String = "इतर उत्पन्न"
    open val externalBorrowing: String = "उसने निधी (बाह्य कर्ज)"
    open val externalInvestmentDisbursed: String = "बाह्य गुंतवणूक (FD / इतर गट कर्ज)"
    open val externalInvestmentReturn: String = "बाह्य गुंतवणूक मुद्दल परत"
    open val externalInvestmentInterest: String = "बाह्य गुंतवणूक व्याज मिळाले"
    open val cashFlowBreakdown: String = "कालावधीतील जमा-खर्च तपशील"
    open val inflow: String = "एकूण जमा"
    open val outflow: String = "एकूण खर्च / वाटप"
    open val recentTransactions: String = "अलीकडील नोंदी"
    open val viewAll: String = "संपूर्ण रोजकीर्द"

    // कृती
    open val addTransaction: String = "नोंद करा"
    open val editTransaction: String = "नोंद दुरुस्ती"
    open val addMember: String = "नवीन सभासद"
    open val editMember: String = "सभासद माहिती दुरुस्ती"
    open val editGroupSettings: String = "नियम व तपशील बदला"
    open val delete: String = "काढून टाका"
    open val save: String = "जतन करा"
    open val cancel: String = "रद्द करा"
    open val confirmDeleteTitle: String = "खात्री करा"
    open val confirmDeleteMemberMessage: String = "हा सभासद खात्यातून कमी करायचा का? मागील रोजकीर्द नोंदी सुरक्षित राहतील."
    open val confirmDeleteTransactionMessage: String = "ही आर्थिक नोंद रोजकीर्दीतून कायमची हटवायची का?"

    // रिक्त अवस्था
    open val noTransactionsYet: String = "या कालावधीत कोणतीही नोंद नाही"
    open val noTransactionsHint: String = "बचत, कर्ज वाटप, वसुली किंवा खर्च नोंदवण्यासाठी 'नोंद करा' बटण वापरा."
    open val noMembersYet: String = "अद्याप सभासद जोडलेले नाहीत"
    open val noMembersHint: String = "प्रत्येक सभासदाचे पासबुक व येणे कर्ज बाकी पाहण्यासाठी सभासद जोडा."

    // अर्ज व तपशील संज्ञा
    open val groupName: String = "बचत गटाचे नाव"
    open val monthlySavingDefault: String = "मासिक बचत हप्ता (₹)"
    open val interestRateDefault: String = "नेहमीचा व्याजदर (%)"
    open val secondaryInterestRateDefault: String = "जादा व्याजदर (%)"
    open val dueDayOfMonthLabel: String = "हप्ता भरण्याची तारीख (दरमहा)"
    open val dailyFineLabel: String = "दररोजचा दंड (₹)"
    open val lateFeeDefault: String = "उशीरा दंड रक्कम (₹)"
    open val bankNameOptional: String = "बँकेचे नाव (ऐच्छिक)"
    open val memberName: String = "सभासदाचे पूर्ण नाव"
    open val phone: String = "मोबाईल नंबर"
    open val memberEmail: String = "ई-मेल (ऐच्छिक)"
    open val role: String = "पद"
    open val selectMember: String = "सभासद निवडा"
    open val noMemberSelected: String = "गट खाते (थेट गटाचा व्यवहार)"
    open val category: String = "व्यवहाराचा प्रकार"
    open val amount: String = "रक्कम (₹)"
    open val date: String = "दिनांक"
    open val note: String = "तपशील / पावती नं."
    open val noteHint: String = "उदा., मासिक हप्ता पावती क्र. 102, बँक चलन"
    open val searchPlaceholder: String = "सभासदाचे नाव किंवा तपशील शोधा..."
    open val allCategories: String = "सर्व नोंदी"

    // सभासद पासबुक
    open val totalSavings: String = "एकूण बचत"
    open val activeLoan: String = "बाकी कर्ज मुद्दल"
    open val interestPaid: String = "भरलेले व्याज"
    open val memberPassbook: String = "सभासद पासबुक"
    open val memberTransactions: String = "खाते उतारा"
    open val recordForMember: String = "नोंद करा"

    // पदाधिकारी
    open val rolePresident: String = "अध्यक्ष"
    open val roleSecretary: String = "सचिव"
    open val roleTreasurer: String = "खजिनदार"
    open val roleMember: String = "सभासद"

    // गट नियम व अहवाल
    open val groupSettingsSection: String = "गट नियम व बँक माहिती"
    open val groupSettingsSubtitle: String = "मासिक बचत हप्ता, 1% व 2% व्याजदर, हप्ता तारीख आणि दंड नियम बदला."
    open val reportsSection: String = "आर्थिक अहवाल व उतारे"
    open val reportsSubtitle: String = "निवडलेल्या कालावधीतील खाते उतारा व आर्थिक पत्रक तयार करा."
    open val exportPdf: String = "पीडीएफ जतन करा"
    open val exportPdfShort: String = "पीडीएफ उतारा"
    open val exportExcel: String = "एक्सेल जतन करा"
    open val exportExcelShort: String = "एक्सेल पत्रक"
    open val sharePdf: String = "पीडीएफ पाठवा"
    open val printNowAction: String = "थेट प्रिंट करा"
    open val masterRegisterTitle: String = "जमा - खर्च पुस्तक व खाते वही"
    open val masterRegisterSubtitle: String = "23 रकान्यांचा संपूर्ण बचत गट हिशोब व ताळेबंद"
    open val masterRegisterCardBadge: String = "23 रकाने • PDF/Excel"
    open val masterRegisterOpenAction: String = "संपूर्ण जमा-खर्च तक्ता (23 रकाने)"
    open val masterRegisterAsOfLabel: String = "अखेर दिनांक:"
    open val masterRegisterMeetingDateLabel: String = "सभेची तारीख:"
    open val masterRegisterEstDateLabel: String = "स्थापना दिनांक:"
    open val masterRegisterPickDateHint: String = "तारीख बदला"
    open val masterRegisterPdfSuccess: String = "जमा-खर्च तक्ता (A4 आडवे PDF) यशस्वीरित्या जतन झाला."
    open val masterRegisterExcelSuccess: String = "जमा-खर्च तक्ता (Excel) यशस्वीरित्या जतन झाला."
    open val masterRegisterPrintStarted: String = "प्रिंट प्रिव्ह्यू उघडत आहे..."

    // जुन्या गटाचा वन-टाइम सेटअप (प्रश्नावली पद्धत)
    open val consolidatedOpeningTitle: String = "वन-टाइम सेटअप (मागील हिशोब)"
    open val consolidatedOpeningSubtitle: String = "जुन्या गटाचा मागील सर्व महिन्यांचा हिशोब ४ सोप्या प्रश्नांत एकाच वेळी भरा."
    open val consolidatedOpeningButton: String = "वन-टाइम सेटअप सुरू करा"
    open val consolidatedOpeningBadge: String = "४ सोपे प्रश्न"
    open val consolidatedCutoffDateLabel: String = "कोणत्या तारखेपर्यंतचा हिशोब:"
    open val consolidatedCutoffHint: String = "मागील महिन्याची शेवटची तारीख निवडा, म्हणजे चालू महिन्यापासून नियमित नोंदी सुरू करता येतील."
    open val consolidatedQuickFillButton: String = "सर्वांना एकसारखी बचत भरा"
    open val consolidatedQuickFillTitle: String = "सर्व सभासदांसाठी एकसारखी बचत भरा"
    open val consolidatedQuickFillMonthsLabel: String = "पूर्ण झालेले महिने (उदा. 24 किंवा 36)"
    open val consolidatedQuickFillAmountLabel: String = "किंवा थेट एकूण बचत रक्कम (₹)"
    open val consolidatedQuickFillApply: String = "सर्वांना लागू करा"
    open val consolidatedMemberTableTitle: String = "सभासदनिहाय जुना हिशोब"
    open val consolidatedLoanHelperHint: String = "टीप: फक्त सध्या बाकी असलेले कर्ज व व्याजदर टाका. जुने फिटलेले कर्ज टाकण्याची गरज नाही."
    open val consolidatedGroupSectionTitle: String = "बँक, हाती रोख व गट शिल्लक"
    open val consolidatedBankBalanceLabel: String = "बँक खात्यातील आजची शिल्लक (₹)"
    open val consolidatedGroupExpenseLabel: String = "गटाचा आजपर्यंतचा एकूण खर्च (₹)"
    open val consolidatedBankLoanTakenLabel: String = "बँक / बाह्य कर्ज घेतले (₹)"
    open val consolidatedBankLoanRepaidLabel: String = "बँक / बाह्य कर्ज परतफेड (₹)"
    open val consolidatedBankIntRecLabel: String = "बँक व्याज मिळाले (₹)"
    open val consolidatedBankIntPaidLabel: String = "बँक व्याज भरलेले (₹)"
    open val consolidatedGroupOtherIncLabel: String = "गटाचे इतर थेट उत्पन्न (₹)"
    open val consolidatedReconTitle: String = "हिशोब मेळ तपासणी (जतन करण्यापूर्वी)"
    open val consolidatedCashAutoLabel: String = "हातातील रोख शिल्लक"
    open val consolidatedReconOkBadge: String = "हिशोब बरोबर आहे"
    open val consolidatedReconWarnBadge: String = "रकमा तपासा"
    open val consolidatedReconWarnBody: String = "वाटप व बँक शिल्लक एकूण जमा रकमेपेक्षा जास्त आहे. कृपया बचत, रोख किंवा बँक शिल्लक अचूक भरली का ते तपासा."
    open val consolidatedSaveAllAction: String = "ड्राफ्ट म्हणून जतन करा"
    open val consolidatedSavedSuccess: String = "जुन्या बचत गटाचा मागील हिशोब व चालू कर्जे यशस्वीरित्या जतन झाली!"
    open val consolidatedExistingNotice: String = "या गटाचा मागील हिशोब ड्राफ्ट स्वरूपात जतन आहे. तुम्ही येथे बदल करू शकता किंवा सर्व बरोबर असल्यास 'अंतिम करा' दाबा."
    open val consolidatedConfirmSaveTitle: String = "माहिती ड्राफ्ट म्हणून जतन करायची का?"
    open val consolidatedConfirmSaveBody: String = "निवडलेल्या तारखेपर्यंतची सर्व सभासदांची बचत, चालू कर्जे आणि गट शिल्लक खात्यात जतन होईल."
    open val consolidatedLoanRepaidExceedsError: String = "काही सभासदांची 'परतफेड रक्कम' ही 'घेतलेल्या कर्जापेक्षा' जास्त आहे. कृपया दुरुस्त करा."

    open val backupSection: String = "मोबाईल बॅकअप"
    open val backupSubtitle: String = "गटाची सर्व सभासद खाती, कर्जे व रोजकीर्द नोंदींची सुरक्षित प्रत मोबाईलवर ठेवा."
    open val backupData: String = "बॅकअप घ्या"
    open val restoreData: String = "बॅकअप परत घ्या"

    // अहवाल शीर्षके
    open val reportStatementTitle: String = "बचत गट • खाते उतारा"
    open val generatedOn: String = "अहवाल दिनांक"
    open val memberAndNote: String = "सभासद / तपशील"
    open val metric: String = "आर्थिक बाब"
    open val direction: String = "जमा / नावे"

    // संदेश
    open val pdfExportSuccess: String = "पीडीएफ खाते उतारा यशस्वीरित्या जतन झाला."
    open val excelExportSuccess: String = "एक्सेल आर्थिक पत्रक यशस्वीरित्या जतन झाले."
    open val backupSuccess: String = "माहितीचा सुरक्षित बॅकअप यशस्वीरित्या जतन झाला."
    open val restoreSuccess: String = "बॅकअपमधून सर्व माहिती यशस्वीरित्या परत आली."
    open val operationFailed: String = "काम पूर्ण झाले नाही. कृपया पुन्हा प्रयत्न करा."
    open val invalidAmountError: String = "कृपया शून्यापेक्षा जास्त रक्कम टाका."
    open val requiredFieldError: String = "ही माहिती भरणे आवश्यक आहे."
    open val membersCountSuffix: String = "सभासद"
    open val entriesCountSuffix: String = "नोंदी"

    // पदाधिकारी लॉगिन व सुरक्षा
    open val officerLoginButton: String = "पदाधिकारी लॉगिन"
    open val officerLoginTitle: String = "पदाधिकारी लॉगिन"
    open val officerSetupPasswordTitle: String = "पदाधिकारी पासवर्ड तयार करा"
    open val officerRoleSelectLabel: String = "पद निवडा"
    open val officerSectionTitle: String = "पदाधिकारी खाते"
    open val officerSectionSubtitle: String = "तुम्ही गटाच्या अध्यक्ष किंवा सचिव खात्यातून लॉगिन केले आहे."
    open val officerPermissionBannerTitle: String = "फक्त पाहण्यासाठी (बदल नाही)"
    open val officerPermissionBannerBody: String = "माहिती भरण्याचा किंवा बदलण्याचा अधिकार फक्त अध्यक्ष आणि सचिव यांना आहे."
    open val officerReadOnlyHint: String = "फक्त अध्यक्ष व सचिव बदल करू शकतात"
    open val passwordLabel: String = "पासवर्ड टाका"
    open val currentPasswordLabel: String = "सध्याचा पासवर्ड"
    open val newPasswordLabel: String = "नवीन पासवर्ड"
    open val confirmPasswordLabel: String = "पुन्हा पासवर्ड टाका"
    open val passwordRuleHint: String = ""
    open val passwordSetupHint: String = "या पदासाठी अद्याप पासवर्ड ठेवलेला नाही. खाली नवीन पासवर्ड ठेवा."
    open val passwordSetStatus: String = "पासवर्ड तयार आहे"
    open val passwordNotSetStatus: String = "पासवर्ड सेट केलेला नाही"
    open val createPasswordAction: String = "पासवर्ड ठेवा व लॉगिन करा"
    open val loginAction: String = "लॉगिन करा"
    open val logoutAction: String = "लॉग आऊट (बाहेर पडा)"
    open val changePasswordAction: String = "पासवर्ड बदला"
    open val officerAccountTitle: String = "पदाधिकारी खाते"
    open val loggedInAsPrefix: String = "सध्याचे लॉगिन:"
    open val passwordTooShortError: String = "पासवर्ड किमान 4 अक्षरे किंवा अंकांचा असावा."
    open val passwordMismatchError: String = "दोन्ही पासवर्ड जुळत नाहीत."
    open val wrongPasswordError: String = "टाकलेला पासवर्ड चुकीचा आहे."
    open val loginLockedError: String = "अनेक वेळा चुकीचा पासवर्ड टाकला आहे. कृपया 30 सेकंदांनी पुन्हा प्रयत्न करा."
    open val officerLoginRequiredMessage: String = "हे काम करण्यासाठी अध्यक्ष किंवा सचिव लॉगिन आवश्यक आहे."
    open val passwordCreatedSuccess: String = "पासवर्ड यशस्वीरित्या तयार झाला आणि लॉगिन झाले."
    open val passwordChangedSuccess: String = "पासवर्ड यशस्वीरित्या बदलला."
    open val loginSuccessMessage: String = "लॉगिन यशस्वी झाले."
    open val logoutSuccessMessage: String = "तुम्ही यशस्वीरित्या लॉग आऊट झाला आहात."

    // नवीन डॅशबोर्ड, बाकी यादी, कर्जवाटप, कर्ज मागणी व जोखीम संज्ञा
    open val viewInfoMode: String = "माहिती पहा"
    open val enterDataMode: String = "माहिती भरा"
    open val savingMonthPrefix: String = "बचत महिना:"
    open val groupTotalCorpusStrip: String = "बचतगटाची एकूण रक्कम"
    open val perMemberShareStrip: String = "बचतगटातील प्रत्येकी वाटा"
    open val groupBalanceStrip: String = "बचतगटाची शिल्लक रक्कम"
    open val groupTotalLoansStrip: String = "बचतगटाने दिलेले एकूण कर्ज"
    open val selectedMemberLoanStrip: String = "निवडलेल्या सभासदाचे कर्ज"
    open val tileMemberLoanDetail: String = "सभासद कर्ज तपशील"
    open val tileMonthlyLoanDisbursement: String = "महिन्याची कर्जवाटप"
    open val tilePendingSavings: String = "बचत येणे बाकी"
    open val tilePendingEmi: String = "कर्जहप्ता येणे बाकी"
    open val tileMonthlyOtherExpense: String = "मासिक इतर खर्च"
    open val tileMonthlyOtherIncome: String = "मासिक इतर उत्पन्न"
    open val tileLoanRequestAndRisk: String = "कर्ज मागणी व जोखीम"
    open val tileAllActiveLoans: String = "सर्व कर्जवाटप"
    open val tileGroupRulesNotices: String = "बचत गट नियम व सूचना"
    open val tileExternalBorrowings: String = "बाह्य कर्ज"
    open val tileExternalInvestments: String = "बाह्य गुंतवणूक"
    open val tileMonthlyReportDownload: String = "मासिक अहवाल डाउनलोड"
    open val tileTotalMembers: String = "एकूण सभासद खाते"
    open val maxMembersLimitError: String = "प्रत्येक बचतगटात जास्तीत जास्त 24 सभासद जोडता येतात."
    open val maxMembersReachedBadge: String = "मर्यादा पूर्ण (24/24)"
    open val enterDataPanelTitle: String = "माहिती भरा (पदाधिकारी पॅनेल)"
    open val enterDataPanelSubtitle: String = "निवडलेल्या महिन्यासाठी बचत जमा, नवीन कर्जवाटप, कर्जहप्ता वसुली व गट नोंदी येथे करा."
    open val quickCollectSaving: String = "मासिक बचत जमा नोंद"
    open val quickDisburseLoan: String = "नवीन कर्ज वाटप (1% / 2%)"
    open val quickCollectEmi: String = "कर्जहप्ता व व्याज वसुली"
    open val quickOtherEntry: String = "इतर उत्पन्न / खर्च / बँक नोंद"
    open val quickAddNotice: String = "नवीन नियम / सूचना जोडा"

    // तक्ता मथळे (Table Headers)
    open val colSrNo: String = "अ.क्र."
    open val colMember: String = "सभासद"
    open val colSaving: String = "बचत"
    open val colFine: String = "दंड"
    open val colLoan: String = "कर्ज"
    open val colLoanAmount: String = "कर्ज रक्कम"
    open val colInterestRate: String = "व्याजदर"
    open val colRateShort: String = "%"
    open val colInterest: String = "व्याज"
    open val colDueDate: String = "भरणा तारीख"
    open val colInstallment: String = "हप्ता"
    open val colPaidInstallment: String = "भरलेला हप्ता"
    open val colSavingMonth: String = "बचत महिना"
    open val colRisk: String = "जोखीम"
    open val colAction: String = "क्रिया"
    open val colTotalRow: String = "एकूण"
    open val colMemberName: String = "सभासदाचे नाव"
    open val colSavingAmount: String = "बचत रक्कम"
    open val colLoanInstallmentGroup: String = "कर्ज हप्ता"
    open val colPrincipal: String = "मुद्दल"
    open val colGrandTotal: String = "एकूण बेरीज"

    // मासिक एकत्रित माहिती भरा तक्ता, महिना लॉक, शिल्लक नियंत्रण व उसने निधी
    open val batchEntryTitle: String = "मासिक सभासद माहिती भरा"
    open val batchEntrySubtitle: String = "सर्व सभासदांची बचत, कर्ज मुद्दल, व्याज व दंड पुढे सरकवून भरा व एकदाच जतन करा."
    open val batchSaveAllAction: String = "सर्व नोंदी एकदाच जतन करा"
    open val batchSavedSuccessMsg: String = "सर्व सभासदांच्या मासिक नोंदी यशस्वीरित्या जतन झाल्या."
    open val batchScrollHint: String = "पुढे सरकवा →"
    open val monthLockedMessage: String = "या महिन्याची मुदत संपली आहे. मागील महिन्यातील नोंदीत बदल करता येत नाही."
    open val monthLockedBadge: String = "महिना बंद (लॉक)"
    open val memberEditLockedMessage: String = "एकदा जतन केलेली सभासद माहिती बदलण्याची परवानगी नाही."
    open val insufficientBalanceError: String = "गटात पुरेशी शिल्लक नाही! कृपया शिल्लक रकमेपेक्षा कमी रक्कम टाका किंवा उसने निधी जोडा."
    open val availableBalanceLabel: String = "उपलब्ध शिल्लक:"
    open val borrowFundsAction: String = "इतर गट / बँकेकडून उसने घ्या"
    open val quickBorrowFunds: String = "उसने निधी नोंद (इतर गट / बँक)"
    open val borrowFundsTitle: String = "उसने निधी नोंद"
    open val borrowSourceLabel: String = "निधीचा स्त्रोत"
    open val borrowSourceGroup: String = "इतर बचत गट"
    open val borrowSourceBank: String = "बँक"
    open val borrowSourceOther: String = "इतर संस्था / व्यक्ती"
    open val borrowLenderNameLabel: String = "कोणाकडून घेतले (गट / बँक / व्यक्तीचे नाव)"
    open val borrowContactLabel: String = "संपर्क क्रमांक / खाते तपशील (ऐच्छिक)"
    open val borrowDueNoteLabel: String = "परतफेड मुदत / तारीख (ऐच्छिक)"
    open val borrowInterestRateLabel: String = "व्याजदर % (ऐच्छिक)"
    open val borrowSuccessMsg: String = "उसने निधी यशस्वीरित्या गट खात्यात जमा झाला."

    // नियम माहिती पट्ट्या
    open val currentSavingRulePrefix: String = "सध्याचा बचतहप्ता:"
    open val currentDailyFinePrefix: String = "सध्याचा दंड:"
    open val currentDueDatePrefix: String = "सध्याची भरणा तारीख:"
    open val perMonthSuffix: String = "प्रतिमहा"
    open val perDaySuffix: String = "प्रतिदिवस"
    open val dayOfMonthSuffix: String = "तारीख प्रतिमहा"

    // बचत व कर्जहप्ता बाकी स्क्रीन्स
    open val pendingSavingsSectionTitle: String = "बचत येणे बाकी असलेले सभासद"
    open val paidSavingsSectionTitle: String = "बचत जमा केलेले सभासद"
    open val pendingEmiSectionTitle: String = "कर्जहप्ता येणे बाकी असलेले सभासद"
    open val paidEmiSectionTitle: String = "कर्जहप्ता जमा केलेले सभासद"
    open val allSavingsCollectedEmpty: String = "या महिन्याची सर्व सभासदांची बचत पूर्णपणे जमा झाली आहे."
    open val allEmisCollectedEmpty: String = "या महिन्याचे सर्व सक्रिय कर्जहप्ते जमा झाले आहेत."
    open val noPaidEntriesThisMonth: String = "या महिन्यात अद्याप कोणतीही जमा नोंद नाही."
    open val collectNowAction: String = "जमा करा"

    // कर्ज तपशील व सर्व कर्जवाटप
    open val allActiveLoansTitle: String = "सध्याची सर्व कर्जवाटप"
    open val allActiveLoansTableTitle: String = "बचतगटाची सध्याची सर्व कर्जवाटप"
    open val noActiveLoansEmpty: String = "सध्या गटात कोणतेही चालू कर्ज बाकी नाही."
    open val memberLoansTitle: String = "सभासदाने घेतलेले कर्ज"
    open val takenLoansTableTitle: String = "घेतलेली कर्जे माहिती"
    open val emiAndFineTableTitle: String = "कर्जहप्ता व दंड माहिती"
    open val lastTenEmisTableTitle: String = "संपूर्ण कर्जहप्ता इतिहास"
    open val allEmisHistoryTableTitle: String = "संपूर्ण कर्जहप्ता इतिहास"
    open val noLoanHistoryEmpty: String = "या सभासदाचे अद्याप कोणतेही कर्ज किंवा हप्ता नोंद नाही."
    open val chooseMemberToInspect: String = "तपशील पाहण्यासाठी सभासद निवडा"
    open val colRemainingLoan: String = "शिल्लक कर्ज"
    open val interestOnlyHelperHint: String = "फक्त व्याज भरायचे असल्यास मुद्दल 0 ठेवा; व्याज रक्कम आवश्यकतेनुसार बदलता येते."

    // स्वतंत्र मासिक अहवाल व महिनानिहाय पाने (मूळ सहकारी बँकिंग शब्दरचना)
    open val monthlyReportTitle: String = "मासिक सारांश अहवाल"
    open val reportGeneratedDateLabel: String = "अहवाल दिनांक:"
    open val flowSectionTitle: String = "मासिक निधी ताळेबंद"
    open val flowOpeningBalance: String = "प्रारंभिक शिल्लक"
    open val flowMonthlyInflow: String = "मासिक आवक तपशील"
    open val flowTotalAvailable: String = "एकूण उपलब्ध निधी"
    open val flowMonthlyDisbursed: String = "चालू महिन्याचे कर्ज वाटप"
    open val flowMonthlyOtherExpense: String = "इतर खर्च / परतफेड"
    open val flowTotalOutflow: String = "एकूण वाटप व खर्च"
    open val flowClosingBalance: String = "महिनाअखेर शिल्लक"
    open val shareWhatsAppAction: String = "व्हॉट्सॲपवर पाठवा"
    open val shareWhatsAppChooserTitle: String = "मासिक अहवाल शेअर करा"
    open val tileMonthlyReportView: String = "मासिक अहवाल व शेअर"
    open val monthlyDisbursementsTitle: String = "या महिन्यातील कर्जवाटप"
    open val monthlyDisbursementsTableTitle: String = "महिन्यातील सर्व कर्जवाटप नोंदी"
    open val noMonthlyDisbursementsEmpty: String = "निवडलेल्या महिन्यात कोणतेही नवीन कर्जवाटप झालेले नाही."
    open val monthlyExpenseEmpty: String = "निवडलेल्या महिन्यात कोणताही इतर खर्च झालेला नाही."
    open val monthlyIncomeEmpty: String = "निवडलेल्या महिन्यात कोणतेही इतर उत्पन्न किंवा अनुदान नोंदवलेले नाही."
    open val colParticulars: String = "तपशील"
    open val colDateShort: String = "दिनांक"
    open val colAmountShort: String = "रक्कम"

    // कर्ज मागणी व कर्ज जोखीम
    open val loanRequestAndRiskTitle: String = "कर्ज मागणी व कर्ज जोखीम"
    open val newLoanRequestTitle: String = "नवीन कर्ज मागणी करा"
    open val submitLoanRequestAction: String = "कर्ज मागणी विनंती जमा करा"
    open val requestedMembersListTitle: String = "कर्ज मागणी केलेले सभासद यादी"
    open val noLoanRequestsEmpty: String = "सध्या कोणतीही प्रलंबित कर्ज मागणी नाही."
    open val approveAndDisburseAction: String = "मंजूर"
    open val rejectRequestAction: String = "रद्द"
    open val currentLoanRiskTitle: String = "सध्याचे कर्ज जोखीम प्रमाण"
    open val perMemberSharePrefix: String = "प्रत्येकी बचतगटातील वाटा:"
    open val riskNone: String = "नाही"
    open val riskModerate: String = "थोडी"
    open val riskHigh: String = "जास्त"
    open val loanRequestSubmittedMsg: String = "कर्ज मागणी विनंती यशस्वीरित्या नोंदवली गेली."
    open val loanRequestApprovedMsg: String = "कर्ज मागणी मंजूर करून कर्जवाटप नोंदवले गेले."
    open val loanRequestRejectedMsg: String = "कर्ज मागणी रद्द करण्यात आली."
    open val loanDisbursedSuccessMsg: String = "नवीन कर्जवाटप यशस्वीरित्या नोंदवले गेले."
    open val emiRecordedSuccessMsg: String = "कर्जहप्ता व व्याज यशस्वीरित्या जमा झाले."
    open val savingRecordedSuccessMsg: String = "मासिक बचत यशस्वीरित्या जमा झाली."

    // नियम व सूचना
    open val rulesAndNoticesTitle: String = "बचत गट नियम व सूचना"
    open val activeRulesCardTitle: String = "बचत गटाचे सध्याचे नियम"
    open val noticesBoardTitle: String = "महत्त्वाच्या सूचना व ठराव"
    open val addNoticeAction: String = "नवीन सूचना जोडा"
    open val noticeTitleLabel: String = "सूचनेचे शीर्षक"
    open val noticeContentLabel: String = "सूचना / नियमाचा तपशील"
    open val noNoticesYet: String = "अद्याप कोणत्याही अतिरिक्त सूचना नोंदवलेल्या नाहीत."
    open val noticeSavedMsg: String = "नवीन सूचना यशस्वीरित्या जतन झाली."
    open val regularRateLabel: String = "नियमित दर"
    open val extraRateLabel: String = "अतिरिक्त दर"
    open val backAction: String = "मागे जा"
    open val recordLoanTitle: String = "नवीन कर्ज वाटप नोंद"
    open val recordEmiTitle: String = "कर्जहप्ता व व्याज जमा"
    open val principalRepayLabel: String = "कर्ज मुद्दल हप्ता (₹)"
    open val interestAmountLabel: String = "व्याज रक्कम (₹)"
    open val fineAmountLabel: String = "दंड रक्कम (₹)"
    open val selectInterestRateLabel: String = "व्याजदर निवडा (%)"
    open val fullMonthInterestRuleBadge: String = "नियम: 1 ते 15 तारीख वाटप — संपूर्ण महिन्याचे व्याज लागू"
    open val halfMonthInterestRuleBadge: String = "नियम: 16 ते महिनाअखेर वाटप — पहिल्या महिन्यात 15 दिवसांचे (अर्धे) व्याज"
    open val halfMonthInterestShortBadge: String = "15 दिवस (50%)"
    open val halfMonthEmiNotice: String = "16 ते महिनाअखेर दरम्यान कर्ज वाटप झाल्यामुळे पहिल्या महिन्यासाठी 15 दिवसांचे अर्धे व्याज घेतले आहे."
    open val firstMonthInterestLabel: String = "पहिले महिना व्याज:"
    open val nextMonthRegularInterestLabel: String = "पुढील महिन्यापासून:"
    open val monthlyRegularInterestLabel: String = "मासिक व्याज:"

    // गट सिंक व प्रवेश (कोणतेही तृतीय-पक्ष ब्रँड नाव पोस्ट-लॉगिन मध्ये नाही)
    open val cloudSignInTitle: String = "संचय समृद्धी सुरक्षित प्रवेश"
    open val cloudSignInSubtitle: String = "आपल्या बचत गटाचा सर्व हिशोब सुरक्षित क्लाऊड सर्व्हरवर जतन राहतो, जेणेकरून अध्यक्ष, सचिव व सर्व सभासदांना अचूक व ताजी माहिती दिसते."
    open val cloudFeatureBackup: String = "प्रत्येक बचत गटासाठी स्वतंत्र गट कोड आणि सुरक्षित डेटा संग्रहण."
    open val cloudFeatureQuotaSafe: String = "अ‍ॅप उघडताच गटाची ताजी माहिती आपोआप सिंक होते."
    open val cloudFeatureRoleProtection: String = "नोंदी करण्याचा व सुधारणा करण्याचा अधिकार केवळ अध्यक्ष व सचिवांकडे सुरक्षित."
    open val googleSignInButton: String = "प्रवेश करा"
    open val cloudSigningInStatus: String = "प्रवेश सुरू आहे..."
    open val cloudPrivacyFooter: String = "गटाची सर्व आर्थिक माहिती गट कोडनुसार सुरक्षितरीत्या जतन राहते."
    open val cloudSectionTitle: String = "ऑनलाइन सर्व्हर सिंक"
    open val cloudSectionSubtitle: String = "गटाचा सर्व हिशोब सुरक्षित ऑनलाइन सर्व्हरवर सिंक करा."
    open val cloudQuotaSafeBadge: String = "डेटा अद्ययावत आहे"
    open val cloudPendingPushStatus: String = "स्थानिक बदल सिंक करणे बाकी..."
    open val cloudSyncNowButton: String = "सर्व्हर सिंक करा"
    open val cloudSyncingStatus: String = "डेटा सिंक होत आहे..."
    open val cloudSyncedStatus: String = "डेटा अद्ययावत आहे"
    open val cloudLocalOnlyStatus: String = "स्थानिक सुरक्षितता सक्रिय"
    open val cloudVersionPrefix: String = "सिंक आवृत्ती:"
    open val cloudSyncCooldownMsg: String = "कृपया 5 सेकंदांनंतर पुन्हा सिंक तपासा."
    open val cloudSyncSuccessMsg: String = "ताजी माहिती यशस्वीरित्या सिंक झाली."
    open val cloudUpToDateMsg: String = "सर्व माहिती आधीच अद्ययावत आहे."
    open val googleSignOutButton: String = "सत्र बाहेर पडा"

    // गट कोड लॉगिन, सभासद पासवर्ड (2027) व डॅशबोर्ड
    open val groupCodeBadgePrefix: String = "बचतगट कोड:"
    open val groupCodeInputLabel: String = "बचतगट कोड"
    open val groupSearchAction: String = "शोधा"
    open val groupNameHintPlaceholder: String = "बचतगट कोड टाकून बचतगट शोधा"
    open val groupFoundTitle: String = "बचतगट सापडला आहे!"
    open val groupFoundBody: String = "कृपया सभासद लिस्ट मधून आपले नाव सिलेक्ट करून लॉगिन करा."
    open val groupNotFoundMessage: String = "हा बचतगट कोड सापडला नाही. कृपया योग्य कोड तपासा."
    open val selectMemberLoginLabel: String = "सभासद"
    open val selectMemberPlaceholder: String = "आपले नाव निवडा"
    open val memberLoginButton: String = "लॉगिन करा"
    open val forgotGroupCodeLabel: String = "बचतगट कोड विसरला?"
    open val forgotGroupCodeHelp: String = "कृपया आपल्या बचतगटाच्या अध्यक्ष किंवा सचिवांशी संपर्क साधून बचतगट कोड व प्रवेश माहिती मिळवा."
    open val switchGroupAction: String = "बचतगट बदला"
    open val yourShareStrip: String = "बचतगटातील तुमचा वाटा"
    open val yourLoanStrip: String = "तुम्ही घेतलेले एकूण कर्ज"
    open val tileYourLoan: String = "तुम्ही घेतलेले कर्ज"
    open val tileGovtSchemes: String = "शासकीय योजना"
    open val govtSchemesTitle: String = "बचत गट व ग्रामीण शासकीय योजना"
    open val aboutUsTitle: String = "आमच्याबद्दल"
    open val contactUsTitle: String = "संपर्क साधा"
    open val shareAppTitle: String = "SHARE"
    open val defaultPasswordHintLabel: String = ""
    open val groupNameLabel: String = "बचतगटाचे नाव"
    open val officerPasswordHint: String = "पासवर्ड"
    open val unlockAction: String = "लॉगिन करा"
    open val cancelAction: String = "रद्द करा"
    open val refreshAction: String = "ताजे करा"

    // सुपर अ‍ॅडमिन (गोपनीय)
    open val superAdminTitle: String = "सुपर अ‍ॅडमिन पॅनेल"
    open val superAdminSubtitle: String = "नवीन बचत गट नोंदणी, गट कोड निर्मिती आणि गट व्यवस्थापन"
    open val superAdminPinPrompt: String = "सुपर अ‍ॅडमिन पिन टाका"
    open val superAdminSetPinTitle: String = "प्रथमच सुपर अ‍ॅडमिन पिन सेट करा"
    open val superAdminUnauthorized: String = "या विभागात प्रवेशाचा अधिकार केवळ अधिकृत सुपर अ‍ॅडमिनलाच आहे."
    open val superAdminCreateGroup: String = "नवीन बचत गट नोंदणी करा"
    open val superAdminGroupRegisteredMsg: String = "नवीन बचत गट कोडसह यशस्वीरित्या जोडला गेला!"

    fun officerRoleLabel(role: OfficerRole): String = when (role) {
        OfficerRole.PRESIDENT -> rolePresident
        OfficerRole.SECRETARY -> roleSecretary
    }

    fun riskLabel(level: LoanRiskLevel): String = when (level) {
        LoanRiskLevel.NONE -> riskNone
        LoanRiskLevel.MODERATE -> riskModerate
        LoanRiskLevel.HIGH -> riskHigh
    }

    fun transactionTypeLabel(type: TransactionType): String = when (type) {
        TransactionType.MONTHLY_SAVING -> monthlySavings
        TransactionType.EXTRA_SAVING -> extraSavings
        TransactionType.SAVING_REFUND -> savingRefunds
        TransactionType.LOAN_DISBURSED -> loansDisbursed
        TransactionType.LOAN_REPAYMENT -> loanRepayments
        TransactionType.LOAN_INTEREST -> interestEarned
        TransactionType.LATE_FEE -> lateFees
        TransactionType.BANK_DEPOSIT -> bankDeposits
        TransactionType.BANK_WITHDRAWAL -> bankWithdrawals
        TransactionType.BANK_LOAN_REPAYMENT -> bankLoanRepayments
        TransactionType.BANK_INTEREST_RECEIVED -> bankInterestReceived
        TransactionType.BANK_INTEREST_PAID -> bankInterestPaid
        TransactionType.OTHER_EXPENSE -> otherExpenses
        TransactionType.OTHER_INCOME -> otherIncome
        TransactionType.EXTERNAL_BORROWING -> externalBorrowing
        TransactionType.EXTERNAL_INVESTMENT_DISBURSED -> externalInvestmentDisbursed
        TransactionType.EXTERNAL_INVESTMENT_PRINCIPAL_RETURN -> externalInvestmentReturn
        TransactionType.EXTERNAL_INVESTMENT_INTEREST -> externalInvestmentInterest
    }

    fun periodLabel(period: PeriodFilter): String = when (period) {
        PeriodFilter.THIS_MONTH -> thisMonth
        PeriodFilter.LAST_3_MONTHS -> last3Months
        PeriodFilter.THIS_YEAR -> thisYear
        PeriodFilter.ALL_TIME -> allTime
    }

    fun roleLabel(role: MemberRole): String = when (role) {
        MemberRole.PRESIDENT -> rolePresident
        MemberRole.SECRETARY -> roleSecretary
        MemberRole.TREASURER -> roleTreasurer
        MemberRole.MEMBER -> roleMember
    }
}

val MarathiBankingStrings: AppStrings = AppStrings()

fun stringsForLanguage(@Suppress("UNUSED_PARAMETER") language: AppLanguage): AppStrings =
    MarathiBankingStrings

val LocalAppStrings = staticCompositionLocalOf { MarathiBankingStrings }
