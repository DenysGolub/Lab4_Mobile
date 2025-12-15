package com.example.myapplication

import androidx.lifecycle.*
import kotlinx.coroutines.launch

class ProfileViewModel(private val repository: DataRepository) : ViewModel() {

    private val _mixed = MutableLiveData<List<ProfileItem>>(emptyList())
    val mixed: LiveData<List<ProfileItem>> = _mixed

    init {
        refresh()
    }

    fun refresh() = viewModelScope.launch {
        val users = repository.getUsers()
        val products = repository.getProducts()

        val items = mutableListOf<ProfileItem>()
        items.add(ProfileItem.HeaderItem("Користувачі та їх товари"))

        users.forEach { user ->
            items.add(ProfileItem.UserItem(user))
            val userProducts = products.filter { it.ownerId == user.id }
            if (userProducts.isNotEmpty()) {
                items.add(ProfileItem.ProductRowItem(userProducts))
            }
        }

        _mixed.value = items
    }

    fun addUser(name: String, age: Int) = viewModelScope.launch {
        repository.addUser(User(name = name, age = age))
        refresh()
    }

    fun addProduct(name: String, price: Double, ownerId: Int) = viewModelScope.launch {
        repository.addProduct(Product(name = name, price = price, ownerId = ownerId))
        refresh()
    }

    fun deleteUser(user: User) = viewModelScope.launch {
        repository.deleteUser(user)
        refresh()
    }

    fun deleteProduct(product: Product) = viewModelScope.launch {
        repository.deleteProduct(product)
        refresh()
    }

    fun updateUser(user: User) = viewModelScope.launch {
        repository.updateUser(user)
        refresh()
    }

    fun updateProduct(product: Product) = viewModelScope.launch {
        repository.updateProduct(product)
        refresh()
    }
}
