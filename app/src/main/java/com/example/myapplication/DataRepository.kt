package com.example.myapplication

class DataRepository(db: AppDatabase) {

    private val userDao = db.userDao
    private val productDao = db.productDao

    suspend fun getUsers() = userDao.getAll()
    suspend fun getProducts() = productDao.getAll()

    suspend fun addUser(user: User) = userDao.insert(user)
    suspend fun deleteUser(user: User) = userDao.delete(user)

    suspend fun updateUser(user: User) = userDao.update(user)

    suspend fun addProduct(product: Product) = productDao.insert(product)
    suspend fun updateProduct(product: Product) = productDao.update(product)
    suspend fun deleteProduct(product: Product) = productDao.delete(product)
}
