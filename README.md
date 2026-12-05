# Cybite: E-Commerce Android App

A shopping app built with Kotlin, Jetpack Compose and Material 3.
It uses sample data only (no backend or payment gateway), as required.

## Features
- Splash, Home (auto-scrolling banners, categories, trending picks, deals) and Categories
- Product listing with category, sort and offers filters
- Product details with size selection, quantity and Add to Cart / Buy Now
- Live search with recent and popular searches
- Cart with quantity controls, promo code and price summary
- Checkout with address selection, payment method and order summary, then an order success screen
- Login and registration with validation
- Account screen, order history, order details with status timeline, wishlist and saved addresses
- Animations: splash, staggered screen entrances, press and heart effects, animated bottom bar, order timeline

## Demo login
- Email: demo@cybite.com
- Password: 123456
(Or create a new account on the Register screen. Tap the demo box on the Login screen to fill the fields.)
- Promo code: CYBITE10 (10% off)

## Tech
- Kotlin, Jetpack Compose, Material 3
- MVVM with ViewModel and StateFlow
- Navigation Compose, Coil for images

## Project structure
- data: models and sample data
- navigation: routes and the navigation graph
- viewmodel: cart, search, auth and order state
- ui/components: reusable UI pieces
- ui/screens: all app screens
- ui/theme: colors, typography and shapes

## Notes
- Login, orders and addresses are kept in memory, so they reset when the app is closed.
- Payment Methods, Help & Support and Settings in the Account menu show a message only.
- Google sign-in is a demo button.
- Product photos are free-license images.

  ## 📥 Download

Download the latest APK and install Cybite on your Android device.

[Download Latest Release](../../releases/latest)

## 🚀 Installation
1. Download the APK from Releases.
2. Allow installation from unknown sources if prompted.
3. Install and launch Cybite.

