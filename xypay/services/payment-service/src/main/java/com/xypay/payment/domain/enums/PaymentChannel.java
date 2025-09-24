package com.xypay.payment.domain.enums;

/**
 * Enumeration for different payment channels through which payments can be initiated
 */
public enum PaymentChannel {
    
    // Web Channels
    WEB("Web Browser", "WEB", "BROWSER"),
    WEB_DESKTOP("Web Desktop", "WEB", "DESKTOP"),
    WEB_MOBILE("Web Mobile", "WEB", "MOBILE"),
    WEB_TABLET("Web Tablet", "WEB", "TABLET"),
    
    // Mobile App Channels
    MOBILE_APP("Mobile Application", "MOBILE_APP", "NATIVE"),
    ANDROID_APP("Android Application", "MOBILE_APP", "ANDROID"),
    IOS_APP("iOS Application", "MOBILE_APP", "IOS"),
    WINDOWS_APP("Windows Application", "MOBILE_APP", "WINDOWS"),
    MACOS_APP("macOS Application", "MOBILE_APP", "MACOS"),
    LINUX_APP("Linux Application", "MOBILE_APP", "LINUX"),
    
    // Point of Sale Channels
    POS("Point of Sale", "POS", "TERMINAL"),
    POS_TERMINAL("POS Terminal", "POS", "TERMINAL"),
    POS_MOBILE("Mobile POS", "POS", "MOBILE"),
    POS_TABLET("Tablet POS", "POS", "TABLET"),
    POS_KIOSK("POS Kiosk", "POS", "KIOSK"),
    POS_SELF_SERVICE("Self-Service POS", "POS", "SELF_SERVICE"),
    
    // ATM Channels
    ATM("ATM", "ATM", "TERMINAL"),
    ATM_CASH("ATM Cash", "ATM", "CASH"),
    ATM_CARD("ATM Card", "ATM", "CARD"),
    ATM_MOBILE("ATM Mobile", "ATM", "MOBILE"),
    
    // Phone Channels
    PHONE("Phone", "PHONE", "VOICE"),
    PHONE_IVR("Phone IVR", "PHONE", "IVR"),
    PHONE_AGENT("Phone Agent", "PHONE", "AGENT"),
    PHONE_AUTOMATED("Phone Automated", "PHONE", "AUTOMATED"),
    PHONE_MANUAL("Phone Manual", "PHONE", "MANUAL"),
    
    // SMS Channels
    SMS("SMS", "SMS", "TEXT"),
    SMS_USSD("SMS USSD", "SMS", "USSD"),
    SMS_STK("SMS STK", "SMS", "STK"),
    
    // Email Channels
    EMAIL("Email", "EMAIL", "TEXT"),
    EMAIL_LINK("Email Link", "EMAIL", "LINK"),
    EMAIL_FORM("Email Form", "EMAIL", "FORM"),
    
    // API Channels
    API("API", "API", "REST"),
    API_REST("REST API", "API", "REST"),
    API_GRAPHQL("GraphQL API", "API", "GRAPHQL"),
    API_SOAP("SOAP API", "API", "SOAP"),
    API_WEBHOOK("Webhook API", "API", "WEBHOOK"),
    API_SDK("SDK API", "API", "SDK"),
    
    // Third-Party Integrations
    THIRD_PARTY("Third Party", "THIRD_PARTY", "INTEGRATION"),
    PARTNER_API("Partner API", "THIRD_PARTY", "PARTNER"),
    MERCHANT_API("Merchant API", "THIRD_PARTY", "MERCHANT"),
    GATEWAY_API("Gateway API", "THIRD_PARTY", "GATEWAY"),
    PSP_API("PSP API", "THIRD_PARTY", "PSP"),
    
    // Social Media Channels
    FACEBOOK("Facebook", "SOCIAL", "FACEBOOK"),
    TWITTER("Twitter", "SOCIAL", "TWITTER"),
    INSTAGRAM("Instagram", "SOCIAL", "INSTAGRAM"),
    LINKEDIN("LinkedIn", "SOCIAL", "LINKEDIN"),
    YOUTUBE("YouTube", "SOCIAL", "YOUTUBE"),
    TIKTOK("TikTok", "SOCIAL", "TIKTOK"),
    SNAPCHAT("Snapchat", "SOCIAL", "SNAPCHAT"),
    WHATSAPP("WhatsApp", "SOCIAL", "WHATSAPP"),
    TELEGRAM("Telegram", "SOCIAL", "TELEGRAM"),
    DISCORD("Discord", "SOCIAL", "DISCORD"),
    SLACK("Slack", "SOCIAL", "SLACK"),
    MICROSOFT_TEAMS("Microsoft Teams", "SOCIAL", "TEAMS"),
    
    // Messaging Platforms
    MESSAGING("Messaging", "MESSAGING", "PLATFORM"),
    CHATBOT("Chatbot", "MESSAGING", "BOT"),
    LIVE_CHAT("Live Chat", "MESSAGING", "LIVE"),
    SUPPORT_CHAT("Support Chat", "MESSAGING", "SUPPORT"),
    
    // E-commerce Platforms
    ECOMMERCE("E-commerce", "ECOMMERCE", "PLATFORM"),
    SHOPIFY("Shopify", "ECOMMERCE", "SHOPIFY"),
    WOOCOMMERCE("WooCommerce", "ECOMMERCE", "WOOCOMMERCE"),
    MAGENTO("Magento", "ECOMMERCE", "MAGENTO"),
    BIGCOMMERCE("BigCommerce", "ECOMMERCE", "BIGCOMMERCE"),
    PRESTASHOP("PrestaShop", "ECOMMERCE", "PRESTASHOP"),
    OPENCART("OpenCart", "ECOMMERCE", "OPENCART"),
    AMAZON("Amazon", "ECOMMERCE", "AMAZON"),
    EBAY("eBay", "ECOMMERCE", "EBAY"),
    ALIBABA("Alibaba", "ECOMMERCE", "ALIBABA"),
    WALMART("Walmart", "ECOMMERCE", "WALMART"),
    TARGET("Target", "ECOMMERCE", "TARGET"),
    
    // Gaming Platforms
    GAMING("Gaming", "GAMING", "PLATFORM"),
    STEAM("Steam", "GAMING", "STEAM"),
    XBOX("Xbox", "GAMING", "XBOX"),
    PLAYSTATION("PlayStation", "GAMING", "PLAYSTATION"),
    NINTENDO("Nintendo", "GAMING", "NINTENDO"),
    EPIC_GAMES("Epic Games", "GAMING", "EPIC"),
    ORIGIN("Origin", "GAMING", "ORIGIN"),
    UPLAY("Uplay", "GAMING", "UPLAY"),
    BATTLE_NET("Battle.net", "GAMING", "BATTLE_NET"),
    
    // Streaming Platforms
    STREAMING("Streaming", "STREAMING", "PLATFORM"),
    NETFLIX("Netflix", "STREAMING", "NETFLIX"),
    AMAZON_PRIME("Amazon Prime", "STREAMING", "AMAZON_PRIME"),
    DISNEY_PLUS("Disney+", "STREAMING", "DISNEY_PLUS"),
    HULU("Hulu", "STREAMING", "HULU"),
    HBO_MAX("HBO Max", "STREAMING", "HBO_MAX"),
    APPLE_TV("Apple TV+", "STREAMING", "APPLE_TV"),
    YOUTUBE_PREMIUM("YouTube Premium", "STREAMING", "YOUTUBE_PREMIUM"),
    SPOTIFY("Spotify", "STREAMING", "SPOTIFY"),
    APPLE_MUSIC("Apple Music", "STREAMING", "APPLE_MUSIC"),
    AMAZON_MUSIC("Amazon Music", "STREAMING", "AMAZON_MUSIC"),
    
    // Subscription Platforms
    SUBSCRIPTION("Subscription", "SUBSCRIPTION", "PLATFORM"),
    ADOBE_CREATIVE("Adobe Creative", "SUBSCRIPTION", "ADOBE"),
    MICROSOFT_365("Microsoft 365", "SUBSCRIPTION", "MICROSOFT"),
    GOOGLE_WORKSPACE("Google Workspace", "SUBSCRIPTION", "GOOGLE"),
    SLACK_PREMIUM("Slack Premium", "SUBSCRIPTION", "SLACK"),
    ZOOM_PRO("Zoom Pro", "SUBSCRIPTION", "ZOOM"),
    DROPBOX("Dropbox", "SUBSCRIPTION", "DROPBOX"),
    ONEDRIVE("OneDrive", "SUBSCRIPTION", "ONEDRIVE"),
    GOOGLE_DRIVE("Google Drive", "SUBSCRIPTION", "GOOGLE_DRIVE"),
    
    // Banking Channels
    BANKING("Banking", "BANKING", "PLATFORM"),
    ONLINE_BANKING("Online Banking", "BANKING", "ONLINE"),
    MOBILE_BANKING("Mobile Banking", "BANKING", "MOBILE"),
    BRANCH_BANKING("Branch Banking", "BANKING", "BRANCH"),
    TELEPHONE_BANKING("Telephone Banking", "BANKING", "TELEPHONE"),
    
    // Insurance Channels
    INSURANCE("Insurance", "INSURANCE", "PLATFORM"),
    INSURANCE_APP("Insurance App", "INSURANCE", "APP"),
    INSURANCE_WEB("Insurance Web", "INSURANCE", "WEB"),
    INSURANCE_AGENT("Insurance Agent", "INSURANCE", "AGENT"),
    
    // Government Channels
    GOVERNMENT("Government", "GOVERNMENT", "PLATFORM"),
    E_GOVERNMENT("E-Government", "GOVERNMENT", "E_GOV"),
    TAX_PORTAL("Tax Portal", "GOVERNMENT", "TAX"),
    LICENSE_PORTAL("License Portal", "GOVERNMENT", "LICENSE"),
    PERMIT_PORTAL("Permit Portal", "GOVERNMENT", "PERMIT"),
    
    // Healthcare Channels
    HEALTHCARE("Healthcare", "HEALTHCARE", "PLATFORM"),
    HEALTHCARE_APP("Healthcare App", "HEALTHCARE", "APP"),
    TELEMEDICINE("Telemedicine", "HEALTHCARE", "TELEMEDICINE"),
    HOSPITAL_PORTAL("Hospital Portal", "HEALTHCARE", "HOSPITAL"),
    PHARMACY_PORTAL("Pharmacy Portal", "HEALTHCARE", "PHARMACY"),
    
    // Education Channels
    EDUCATION("Education", "EDUCATION", "PLATFORM"),
    LEARNING_MANAGEMENT("Learning Management", "EDUCATION", "LMS"),
    ONLINE_COURSE("Online Course", "EDUCATION", "ONLINE"),
    UNIVERSITY_PORTAL("University Portal", "EDUCATION", "UNIVERSITY"),
    SCHOOL_PORTAL("School Portal", "EDUCATION", "SCHOOL"),
    
    // Travel Channels
    TRAVEL("Travel", "TRAVEL", "PLATFORM"),
    AIRLINE_APP("Airline App", "TRAVEL", "AIRLINE"),
    HOTEL_APP("Hotel App", "TRAVEL", "HOTEL"),
    CAR_RENTAL("Car Rental", "TRAVEL", "CAR_RENTAL"),
    TRAVEL_AGENT("Travel Agent", "TRAVEL", "AGENT"),
    BOOKING_PORTAL("Booking Portal", "TRAVEL", "BOOKING"),
    
    // Food Delivery Channels
    FOOD_DELIVERY("Food Delivery", "FOOD_DELIVERY", "PLATFORM"),
    UBER_EATS("Uber Eats", "FOOD_DELIVERY", "UBER_EATS"),
    DOORDASH("DoorDash", "FOOD_DELIVERY", "DOORDASH"),
    GRUBHUB("Grubhub", "FOOD_DELIVERY", "GRUBHUB"),
    POSTMATES("Postmates", "FOOD_DELIVERY", "POSTMATES"),
    DELIVEROO("Deliveroo", "FOOD_DELIVERY", "DELIVEROO"),
    
    // Ride Sharing Channels
    RIDE_SHARING("Ride Sharing", "RIDE_SHARING", "PLATFORM"),
    UBER("Uber", "RIDE_SHARING", "UBER"),
    LYFT("Lyft", "RIDE_SHARING", "LYFT"),
    GRAB("Grab", "RIDE_SHARING", "GRAB"),
    BOLT("Bolt", "RIDE_SHARING", "BOLT"),
    
    // Cryptocurrency Channels
    CRYPTO_EXCHANGE("Crypto Exchange", "CRYPTO", "EXCHANGE"),
    CRYPTO_WALLET("Crypto Wallet", "CRYPTO", "WALLET"),
    CRYPTO_APP("Crypto App", "CRYPTO", "APP"),
    DEFI("DeFi", "CRYPTO", "DEFI"),
    NFT_MARKETPLACE("NFT Marketplace", "CRYPTO", "NFT"),
    
    // IoT Channels
    IOT("IoT Device", "IOT", "DEVICE"),
    SMART_HOME("Smart Home", "IOT", "SMART_HOME"),
    WEARABLE("Wearable", "IOT", "WEARABLE"),
    SMART_CAR("Smart Car", "IOT", "SMART_CAR"),
    SMART_APPLIANCE("Smart Appliance", "IOT", "SMART_APPLIANCE"),
    
    // Voice Assistants
    VOICE_ASSISTANT("Voice Assistant", "VOICE", "ASSISTANT"),
    ALEXA("Alexa", "VOICE", "ALEXA"),
    GOOGLE_ASSISTANT("Google Assistant", "VOICE", "GOOGLE_ASSISTANT"),
    SIRI("Siri", "VOICE", "SIRI"),
    CORTANA("Cortana", "VOICE", "CORTANA"),
    
    // AR/VR Channels
    AR("Augmented Reality", "AR", "REALITY"),
    VR("Virtual Reality", "VR", "REALITY"),
    MIXED_REALITY("Mixed Reality", "MR", "REALITY"),
    
    // Blockchain Channels
    BLOCKCHAIN("Blockchain", "BLOCKCHAIN", "PLATFORM"),
    SMART_CONTRACT("Smart Contract", "BLOCKCHAIN", "SMART_CONTRACT"),
    DAPP("DApp", "BLOCKCHAIN", "DAPP"),
    
    // Other Channels
    KIOSK("Kiosk", "KIOSK", "TERMINAL"),
    VENDING_MACHINE("Vending Machine", "VENDING", "MACHINE"),
    SELF_SERVICE("Self Service", "SELF_SERVICE", "TERMINAL"),
    AUTOMATED("Automated", "AUTOMATED", "SYSTEM"),
    MANUAL("Manual", "MANUAL", "HUMAN"),
    BATCH("Batch", "BATCH", "PROCESSING"),
    SCHEDULED("Scheduled", "SCHEDULED", "AUTOMATED"),
    RECURRING("Recurring", "RECURRING", "AUTOMATED"),
    ONE_TIME("One Time", "ONE_TIME", "MANUAL"),
    INSTANT("Instant", "INSTANT", "REAL_TIME"),
    DELAYED("Delayed", "DELAYED", "SCHEDULED"),
    IMMEDIATE("Immediate", "IMMEDIATE", "REAL_TIME"),
    REAL_TIME("Real Time", "REAL_TIME", "LIVE"),
    OFFLINE("Offline", "OFFLINE", "MANUAL"),
    ONLINE("Online", "ONLINE", "DIGITAL"),
    HYBRID("Hybrid", "HYBRID", "MIXED"),
    MULTI_CHANNEL("Multi Channel", "MULTI_CHANNEL", "INTEGRATED"),
    CROSS_CHANNEL("Cross Channel", "CROSS_CHANNEL", "INTEGRATED"),
    OMNICHANNEL("Omnichannel", "OMNICHANNEL", "INTEGRATED"),
    UNKNOWN("Unknown", "UNKNOWN", "UNKNOWN");
    
    private final String displayName;
    private final String category;
    private final String subCategory;
    
    PaymentChannel(String displayName, String category, String subCategory) {
        this.displayName = displayName;
        this.category = category;
        this.subCategory = subCategory;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getCategory() {
        return category;
    }
    
    public String getSubCategory() {
        return subCategory;
    }
    
    /**
     * Check if this payment channel belongs to a specific category
     */
    public boolean isCategory(String category) {
        return this.category.equalsIgnoreCase(category);
    }
    
    /**
     * Check if this payment channel belongs to a specific sub-category
     */
    public boolean isSubCategory(String subCategory) {
        return this.subCategory.equalsIgnoreCase(subCategory);
    }
    
    /**
     * Check if this is a web-based channel
     */
    public boolean isWebChannel() {
        return isCategory("WEB");
    }
    
    /**
     * Check if this is a mobile app channel
     */
    public boolean isMobileAppChannel() {
        return isCategory("MOBILE_APP");
    }
    
    /**
     * Check if this is a POS channel
     */
    public boolean isPOSChannel() {
        return isCategory("POS");
    }
    
    /**
     * Check if this is an ATM channel
     */
    public boolean isATMChannel() {
        return isCategory("ATM");
    }
    
    /**
     * Check if this is a phone channel
     */
    public boolean isPhoneChannel() {
        return isCategory("PHONE");
    }
    
    /**
     * Check if this is an SMS channel
     */
    public boolean isSMSChannel() {
        return isCategory("SMS");
    }
    
    /**
     * Check if this is an email channel
     */
    public boolean isEmailChannel() {
        return isCategory("EMAIL");
    }
    
    /**
     * Check if this is an API channel
     */
    public boolean isAPIChannel() {
        return isCategory("API");
    }
    
    /**
     * Check if this is a third-party channel
     */
    public boolean isThirdPartyChannel() {
        return isCategory("THIRD_PARTY");
    }
    
    /**
     * Check if this is a social media channel
     */
    public boolean isSocialChannel() {
        return isCategory("SOCIAL");
    }
    
    /**
     * Check if this is a messaging channel
     */
    public boolean isMessagingChannel() {
        return isCategory("MESSAGING");
    }
    
    /**
     * Check if this is an e-commerce channel
     */
    public boolean isEcommerceChannel() {
        return isCategory("ECOMMERCE");
    }
    
    /**
     * Check if this is a gaming channel
     */
    public boolean isGamingChannel() {
        return isCategory("GAMING");
    }
    
    /**
     * Check if this is a streaming channel
     */
    public boolean isStreamingChannel() {
        return isCategory("STREAMING");
    }
    
    /**
     * Check if this is a subscription channel
     */
    public boolean isSubscriptionChannel() {
        return isCategory("SUBSCRIPTION");
    }
    
    /**
     * Check if this is a banking channel
     */
    public boolean isBankingChannel() {
        return isCategory("BANKING");
    }
    
    /**
     * Check if this is a government channel
     */
    public boolean isGovernmentChannel() {
        return isCategory("GOVERNMENT");
    }
    
    /**
     * Check if this is a healthcare channel
     */
    public boolean isHealthcareChannel() {
        return isCategory("HEALTHCARE");
    }
    
    /**
     * Check if this is an education channel
     */
    public boolean isEducationChannel() {
        return isCategory("EDUCATION");
    }
    
    /**
     * Check if this is a travel channel
     */
    public boolean isTravelChannel() {
        return isCategory("TRAVEL");
    }
    
    /**
     * Check if this is a food delivery channel
     */
    public boolean isFoodDeliveryChannel() {
        return isCategory("FOOD_DELIVERY");
    }
    
    /**
     * Check if this is a ride sharing channel
     */
    public boolean isRideSharingChannel() {
        return isCategory("RIDE_SHARING");
    }
    
    /**
     * Check if this is a cryptocurrency channel
     */
    public boolean isCryptocurrencyChannel() {
        return isCategory("CRYPTO");
    }
    
    /**
     * Check if this is an IoT channel
     */
    public boolean isIoTChannel() {
        return isCategory("IOT");
    }
    
    /**
     * Check if this is a voice assistant channel
     */
    public boolean isVoiceAssistantChannel() {
        return isCategory("VOICE");
    }
    
    /**
     * Check if this is an AR/VR channel
     */
    public boolean isARVRChannel() {
        return isCategory("AR") || isCategory("VR") || isCategory("MR");
    }
    
    /**
     * Check if this is a blockchain channel
     */
    public boolean isBlockchainChannel() {
        return isCategory("BLOCKCHAIN");
    }
    
    /**
     * Check if this is a digital channel (web, mobile, API, etc.)
     */
    public boolean isDigitalChannel() {
        return isWebChannel() || isMobileAppChannel() || isAPIChannel() || 
               isEmailChannel() || isSMSChannel() || isSocialChannel() ||
               isMessagingChannel() || isEcommerceChannel() || isGamingChannel() ||
               isStreamingChannel() || isSubscriptionChannel() || isBankingChannel() ||
               isGovernmentChannel() || isHealthcareChannel() || isEducationChannel() ||
               isTravelChannel() || isFoodDeliveryChannel() || isRideSharingChannel() ||
               isCryptocurrencyChannel() || isIoTChannel() || isVoiceAssistantChannel() ||
               isARVRChannel() || isBlockchainChannel();
    }
    
    /**
     * Check if this is a physical channel (POS, ATM, etc.)
     */
    public boolean isPhysicalChannel() {
        return isPOSChannel() || isATMChannel() || isPhoneChannel() ||
               isCategory("KIOSK") || isCategory("VENDING") || isCategory("SELF_SERVICE");
    }
    
    /**
     * Check if this is a real-time channel
     */
    public boolean isRealTimeChannel() {
        return isCategory("REAL_TIME") || isCategory("INSTANT") || isCategory("IMMEDIATE") ||
               isCategory("LIVE") || isWebChannel() || isMobileAppChannel() ||
               isAPIChannel() || isPOSChannel() || isATMChannel();
    }
    
    /**
     * Check if this is an automated channel
     */
    public boolean isAutomatedChannel() {
        return isCategory("AUTOMATED") || isCategory("SCHEDULED") || isCategory("RECURRING") ||
               isCategory("BATCH") || isAPIChannel() || isATMChannel() ||
               isCategory("KIOSK") || isCategory("VENDING") || isCategory("SELF_SERVICE");
    }
    
    /**
     * Get all payment channels for a specific category
     */
    public static PaymentChannel[] getByCategory(String category) {
        return java.util.Arrays.stream(values())
                .filter(channel -> channel.isCategory(category))
                .toArray(PaymentChannel[]::new);
    }
    
    /**
     * Get all payment channels for a specific sub-category
     */
    public static PaymentChannel[] getBySubCategory(String subCategory) {
        return java.util.Arrays.stream(values())
                .filter(channel -> channel.isSubCategory(subCategory))
                .toArray(PaymentChannel[]::new);
    }
    
    /**
     * Get all web channels
     */
    public static PaymentChannel[] getWebChannels() {
        return getByCategory("WEB");
    }
    
    /**
     * Get all mobile app channels
     */
    public static PaymentChannel[] getMobileAppChannels() {
        return getByCategory("MOBILE_APP");
    }
    
    /**
     * Get all POS channels
     */
    public static PaymentChannel[] getPOSChannels() {
        return getByCategory("POS");
    }
    
    /**
     * Get all API channels
     */
    public static PaymentChannel[] getAPIChannels() {
        return getByCategory("API");
    }
    
    /**
     * Get all digital channels
     */
    public static PaymentChannel[] getDigitalChannels() {
        return java.util.Arrays.stream(values())
                .filter(PaymentChannel::isDigitalChannel)
                .toArray(PaymentChannel[]::new);
    }
    
    /**
     * Get all physical channels
     */
    public static PaymentChannel[] getPhysicalChannels() {
        return java.util.Arrays.stream(values())
                .filter(PaymentChannel::isPhysicalChannel)
                .toArray(PaymentChannel[]::new);
    }
    
    /**
     * Get all real-time channels
     */
    public static PaymentChannel[] getRealTimeChannels() {
        return java.util.Arrays.stream(values())
                .filter(PaymentChannel::isRealTimeChannel)
                .toArray(PaymentChannel[]::new);
    }
    
    /**
     * Get all automated channels
     */
    public static PaymentChannel[] getAutomatedChannels() {
        return java.util.Arrays.stream(values())
                .filter(PaymentChannel::isAutomatedChannel)
                .toArray(PaymentChannel[]::new);
    }
}
