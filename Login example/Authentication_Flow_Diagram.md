# 🔄 Complete Authentication Flow Diagram

## 📊 **User Login to Home Page Flow**

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                                    FRONTEND                                        │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Login Page    │    │   OTP Popup     │    │  AuthContext    │    │   Home Page     │
│                 │    │                 │    │                 │    │                 │
│ ┌─────────────┐ │    │ ┌─────────────┐ │    │ ┌─────────────┐ │    │ ┌─────────────┐ │
│ │ Username    │ │    │ │ Enter OTP   │ │    │ │ Store JWT   │ │    │ │ Welcome     │ │
│ │ Password    │ │    │ │ 6 digits    │ │    │ │ Token       │ │    │ │ Message     │ │
│ │ Login Btn   │ │    │ │ Verify Btn  │ │    │ │ Set Auth    │ │    │ │ Logout Btn  │ │
│ └─────────────┘ │    │ └─────────────┘ │    │ │ State       │ │    │ └─────────────┘ │
└─────────────────┘    └─────────────────┘    │ └─────────────┘ │    └─────────────────┘
         │                       │            └─────────────────┘              │
         │                       │                       │                     │
         ▼                       ▼                       ▼                     ▼
    ┌─────────┐            ┌─────────┐            ┌─────────┐            ┌─────────┐
    │ API Call│            │ API Call│            │ Update  │            │ Render  │
    │ /login  │            │/verify- │            │ Context │            │ Home    │
    └─────────┘            │  otp    │            └─────────┘            └─────────┘
         │                       │                       │                     │
         ▼                       ▼                       ▼                     ▼
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                                    BACKEND                                         │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│  AuthController │    │   AuthService   │    │   OtpService    │    │   JwtUtils      │
│                 │    │                 │    │                 │    │                 │
│ ┌─────────────┐ │    │ ┌─────────────┐ │    │ ┌─────────────┐ │    │ ┌─────────────┐ │
│ │ /login      │ │    │ │ Authenticate│ │    │ │ Generate    │ │    │ │ Generate    │ │
│ │ /verify-otp │ │    │ │ Credentials │ │    │ │ 6-digit OTP │ │    │ │ JWT Token   │ │
│ │ /resend-otp │ │    │ │ Call OTP    │ │    │ │ Save to DB  │ │    │ │ Validate    │ │
│ └─────────────┘ │    │ │ Service     │ │    │ │ Send Email  │ │    │ │ Token       │ │
└─────────────────┘    │ └─────────────┘ │    │ └─────────────┘ │    │ └─────────────┘ │
         │              └─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │                       │
         ▼                       ▼                       ▼                       ▼
    ┌─────────┐            ┌─────────┐            ┌─────────┐            ┌─────────┐
    │ Validate│            │ Spring  │            │ Database│            │ JWT     │
    │ Request │            │ Security│            │ Ops     │            │ Signing │
    └─────────┘            └─────────┘            └─────────┘            └─────────┘
         │                       │                       │                       │
         ▼                       ▼                       ▼                       ▼
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                                   DATABASE                                         │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Users Table   │    │  OTP_Codes      │    │  JWT Storage    │
│                 │    │   Table         │    │   (Frontend)    │
│ ┌─────────────┐ │    │ ┌─────────────┐ │    │ ┌─────────────┐ │
│ │ id          │ │    │ │ id          │ │    │ │ localStorage│ │
│ │ username    │ │    │ │ user_id     │ │    │ │ token       │ │
│ │ email       │ │    │ │ otp_code    │ │    │ │ username    │ │
│ │ password    │ │    │ │ expiry_time │ │    │ │ auth state  │ │
│ │ created_at  │ │    │ │ created_at  │ │    │ └─────────────┘ │
│ └─────────────┘ │    │ └─────────────┘ │    └─────────────────┘
└─────────────────┘    └─────────────────┘
```

## 🔄 **Detailed Step-by-Step Flow**

### **Phase 1: User Login (Steps 1-5)**

```
┌─────────────┐    ┌─────────────┐    ┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│   Step 1    │    │   Step 2    │    │   Step 3    │    │   Step 4    │    │   Step 5    │
│             │    │             │    │             │    │             │    │             │
│ User enters │───▶│ Frontend    │───▶│ AuthController│───▶│ AuthService │───▶│ OtpService  │
│ username &  │    │ sends POST  │    │ receives     │    │ authenticates│    │ generates   │
│ password    │    │ /api/auth/  │    │ login request│    │ credentials │    │ & saves OTP │
│             │    │ login       │    │             │    │             │    │             │
└─────────────┘    └─────────────┘    └─────────────┘    └─────────────┘    └─────────────┘
```

### **Phase 2: OTP Generation & Storage (Steps 6-10)**

```
┌─────────────┐    ┌─────────────┐    ┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│   Step 6    │    │   Step 7    │    │   Step 8    │    │   Step 9    │    │   Step 10   │
│             │    │             │    │             │    │             │    │             │
│ Find user   │───▶│ Delete old  │───▶│ Generate    │───▶│ Save OTP    │───▶│ Send OTP    │
│ in database │    │ OTP for user│    │ 6-digit OTP │    │ to database │    │ via email   │
│             │    │             │    │             │    │             │    │ (logged)    │
└─────────────┘    └─────────────┘    └─────────────┘    └─────────────┘    └─────────────┘
```

### **Phase 3: OTP Verification (Steps 11-15)**

```
┌─────────────┐    ┌─────────────┐    ┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│   Step 11   │    │   Step 12   │    │   Step 13   │    │   Step 14   │    │   Step 15   │
│             │    │             │    │             │    │             │    │             │
│ User enters │───▶│ Frontend    │───▶│ AuthController│───▶│ OtpService  │───▶│ AuthService │
│ 6-digit OTP │    │ sends POST  │    │ receives     │    │ verifies    │    │ generates   │
│             │    │ /api/auth/  │    │ OTP request │    │ OTP in DB   │    │ JWT token   │
│             │    │ verify-otp  │    │             │    │             │    │             │
└─────────────┘    └─────────────┘    └─────────────┘    └─────────────┘    └─────────────┘
```

### **Phase 4: JWT Token & Home Page (Steps 16-21)**

```
┌─────────────┐    ┌─────────────┐    ┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│   Step 16   │    │   Step 17   │    │   Step 18   │    │   Step 19   │    │   Step 20   │
│             │    │             │    │             │    │             │    │             │
│ Backend     │───▶│ Frontend    │───▶│ AuthContext │───▶│ PrivateRoute│───▶│ Home Page   │
│ returns JWT │    │ stores JWT  │    │ updates     │    │ checks auth │    │ renders     │
│ token       │    │ in localStorage│    │ auth state │    │ status      │    │ welcome     │
└─────────────┘    └─────────────┘    └─────────────┘    └─────────────┘    └─────────────┘
```

## 🗄️ **Database Operations Flow**

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              DATABASE OPERATIONS                                   │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   User Login    │    │   OTP Storage   │    │   OTP Verify    │    │   OTP Cleanup   │
│                 │    │                 │    │                 │    │                 │
│ SELECT * FROM   │    │ DELETE FROM     │    │ SELECT * FROM   │    │ DELETE FROM     │
│ users WHERE     │    │ otp_codes WHERE │    │ otp_codes WHERE │    │ otp_codes WHERE │
│ username = ?    │    │ user_id = ?     │    │ user_id = ? AND │    │ expiry_time <   │
│                 │    │                 │    │ otp_code = ? AND│    │ NOW()           │
│                 │    │ INSERT INTO     │    │ expiry_time >   │    │                 │
│                 │    │ otp_codes (...) │    │ NOW()           │    │                 │
│                 │    │ VALUES (...)    │    │                 │    │                 │
│                 │    │                 │    │ DELETE FROM     │    │                 │
│                 │    │                 │    │ otp_codes WHERE │    │                 │
│                 │    │                 │    │ id = ?          │    │                 │
└─────────────────┘    └─────────────────┘    └─────────────────┘    └─────────────────┘
```

## 🔐 **JWT Token Flow**

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                                JWT TOKEN FLOW                                     │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Generation    │    │   Storage       │    │   Usage         │    │   Verification  │
│                 │    │                 │    │                 │    │                 │
│ Backend:        │    │ Frontend:       │    │ Frontend:       │    │ Backend:        │
│ jwtUtils.       │    │ localStorage.   │    │ headers: {      │    │ jwtUtils.       │
│ generateToken() │    │ setItem('token',│    │ 'Authorization':│    │ extractUsername │
│                 │    │ token)          │    │ 'Bearer ' +     │    │ (token)         │
│ Returns:        │    │                 │    │ token           │    │                 │
│ eyJhbGciOiJIUzI1│    │                 │    │ }               │    │                 │
│ NiIsInR5cCI6IkpX│    │                 │    │                 │    │                 │
│ VCJ9...         │    │                 │    │                 │    │                 │
└─────────────────┘    └─────────────────┘    └─────────────────┘    └─────────────────┘
```

## 🚀 **Complete Request-Response Flow**

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                            COMPLETE REQUEST FLOW                                   │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────┐    ┌─────────────┐    ┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│   REQUEST   │    │   PROCESS   │    │   DATABASE  │    │   RESPONSE  │    │   FRONTEND  │
│             │    │             │    │             │    │             │    │             │
│ POST /login │───▶│ AuthService │───▶│ Users Table │───▶│ Success     │───▶│ Show OTP    │
│ {username,  │    │ authenticate│    │ OTP Table   │    │ "OTP sent"  │    │ Popup       │
│  password}  │    │ generateOTP │    │             │    │             │    │             │
└─────────────┘    └─────────────┘    └─────────────┘    └─────────────┘    └─────────────┘

┌─────────────┐    ┌─────────────┐    ┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│   REQUEST   │    │   PROCESS   │    │   DATABASE  │    │   RESPONSE  │    │   FRONTEND  │
│             │    │             │    │             │    │             │    │             │
│ POST /verify│───▶│ OtpService  │───▶│ OTP Table   │───▶│ JWT Token   │───▶│ Store Token │
│ -otp        │    │ verifyOTP   │    │ Delete OTP  │    │ {token,     │    │ Redirect to │
│ {username,  │    │ JwtUtils    │    │             │    │  username}  │    │ /home       │
│  otp}       │    │ generateToken│    │             │    │             │    │             │
└─────────────┘    └─────────────┘    └─────────────┘    └─────────────┘    └─────────────┘
```

## 🔄 **Error Handling Flow**

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              ERROR HANDLING FLOW                                   │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────┐    ┌─────────────┐    ┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│   Login     │    │   OTP       │    │   Email     │    │   JWT       │    │   Network   │
│   Errors    │    │   Errors    │    │   Errors    │    │   Errors    │    │   Errors    │
│             │    │             │    │             │    │             │    │             │
│ • Invalid   │    │ • Invalid   │    │ • SMTP      │    │ • Expired   │    │ • Timeout   │
│   credentials│    │   OTP       │    │   auth      │    │   token     │    │ • Connection│
│ • User not  │    │ • Expired   │    │ • Network   │    │ • Invalid   │    │   failed    │
│   found      │    │   OTP       │    │   issues    │    │   signature │    │ • CORS     │
│ • Account   │    │ • Wrong     │    │ • Email     │    │ • Malformed │    │   errors    │
│   locked     │    │   username │    │   not sent  │    │   token     │    │             │
└─────────────┘    └─────────────┘    └─────────────┘    └─────────────┘    └─────────────┘
```

## 📊 **Security Flow**

```
┌─────────────────────────────────────────────────────────────────────────────────────┘
│                              SECURITY FLOW                                         │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────┐    ┌─────────────┐    ┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│   Password  │    │   OTP       │    │   JWT       │    │   CORS      │    │   Rate      │
│   Security  │    │   Security  │    │   Security  │    │   Security  │    │   Limiting  │
│             │    │             │    │             │    │             │    │             │
│ • BCrypt    │    │ • 6-digit   │    │ • HMAC-SHA256│    │ • Origin    │    │ • Login     │
│   hashing   │    │   random    │    │ • Expiration│    │   validation│    │   attempts  │
│ • Salt      │    │ • 5-min     │    │ • Secret    │    │ • Headers   │    │ • OTP       │
│   rounds    │    │   expiry    │    │   key       │    │   validation│    │   requests  │
│ • Secure    │    │ • One-time  │    │ • Claims    │    │ • Methods   │    │ • API calls │
│   comparison│    │   use       │    │   validation│    │   validation│    │             │
└─────────────┘    └─────────────┘    └─────────────┘    └─────────────┘    └─────────────┘
```

## 🎯 **Key Points Summary**

1. **Frontend** handles user interface and API calls
2. **Backend** processes authentication and generates tokens
3. **Database** stores user data and OTPs
4. **JWT** provides stateless authentication
5. **OTP** adds second factor security
6. **Error handling** covers all failure scenarios
7. **Security** is implemented at multiple layers

This flow ensures secure, reliable authentication from login to home page access! 🚀 