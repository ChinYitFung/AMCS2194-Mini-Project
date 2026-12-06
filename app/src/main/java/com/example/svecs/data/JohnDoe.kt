package com.example.svecs.data

import com.example.svecs.category.data.ChiliSauce
import com.example.svecs.customer.model.Customer
import com.example.svecs.order.data.OrderStatus
import com.example.svecs.order.model.Order
import com.example.svecs.orderdetail.logic.OrderDetailItem
import com.example.svecs.orderdetail.logic.OrderDetailItemProduct
import com.example.svecs.shoppingcart.logic.DeliveryDetail
import com.example.svecs.shoppingcart.logic.ShoppingCartCustomer
import com.example.svecs.shoppingcart.logic.ShoppingCartItem
import com.example.svecs.shoppingcart.logic.ShoppingCartProductDetail

object JohnDoe {
    val customer = Customer(
        customerId = 1,
        customerName = "John Doe",
        customerAddress = "Kuala Lumpur, Malaysia.",
        telephoneNum = "60123456789",
        emailAddress = "someone@example.com",
        username = "someone@example.com",
        password = "abc123"
    )
    val shoppingCartItems = listOf(
        ShoppingCartItem(
            productId = ChiliSauceA.product.productId,
            quantity = 8,
            product = ShoppingCartProductDetail(
                productId = ChiliSauceA.product.productId,
                productName = ChiliSauceA.product.productName,
                category = ChiliSauce.category,
                quantity = ChiliSauceA.product.quantity,
                price = ChiliSauceA.product.price,
                productImage = ChiliSauceA.productImage,
                promotion = ChiliSauceA.promotion
            ),
            customer = ShoppingCartCustomer(
                customerId = customer.customerId
            )
        )
    )
    val deliveryDetail = DeliveryDetail(
        customerId = customer.customerId,
        customerName = customer.customerName,
        customerAddress = customer.customerAddress,
        telephoneNumber = customer.telephoneNum,
        emailAddress = customer.emailAddress
    )
    val orders = listOf(
        Order(
            orderId = 1,
            customerId = JohnDoe.customer.customerId,
            customerName = JohnDoe.customer.customerName,
            customerAddress = JohnDoe.customer.customerName,
            telephoneNum = JohnDoe.customer.telephoneNum,
            emailAddress = JohnDoe.customer.emailAddress,
            orderStatus = OrderStatus.pending,
        )
    )
    val orderDetail1 = listOf(
        OrderDetailItem(
            orderId = JohnDoe.orders[0].orderId,
            productId = ChiliSauceA.product.productId,
            quantity = 5,
            price = ChiliSauceA.product.price,
            discountPercentage = ChiliSauceA.promotion.discountPercentage,
            product = OrderDetailItemProduct(
                productName = ChiliSauceA.product.productName,
                productImage = ChiliSauceA.productImage
            )
        )
    )
}