package com.example.myapplication
sealed class ProfileItem {
    data class HeaderItem(val title: String) : ProfileItem()
    data class UserItem(val user: User) : ProfileItem()
    data class ProductRowItem(val products: List<Product>) : ProfileItem()
}
