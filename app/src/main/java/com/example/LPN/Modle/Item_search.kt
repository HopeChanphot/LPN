package com.example.LPN.Modle


class Item_search {
///test
///    lateinit var id: String
    var location: String?=null
    var date: String?=null
    var itm: Int=0
    var qty: Int=0
    var branch:String? = ""


    //    override fun toString(): String {
//        return date.toString()
//    }
    constructor() {}

    constructor(location: String?, date: String?, itm: Int, qty: Int, branch:String) {

        this.location=location
        this.date=date
        this.itm=itm
        this.qty=qty
        this.branch = branch
    }


}