package com.example.LPN.Modle

class Item {

    var br: String ?= null
    var quantity: Int=0
    var ic: String?=null
    var branch: String?=null
    var date: String?=null
    var location: String?=null
    var name:String? = ""
    var price:String? = ""
    var user:String = ""
    var time:String = ""
//    var quantity:Int = 0

    constructor() {}

    constructor(
        br: String,
        branch:String,
        ic: String,
        quantity: Int,
        date: String?,
        location: String?,
        name:String?,
        price:String?,
        user:String,
        time:String

    ) {
        this.br=br
        this.ic = ic
        this.branch = branch
        this.quantity=quantity
        this.date=date
        this.location=location
        this.name = name
        this.price = price
        this.user = user
        this.time = time
    }

}