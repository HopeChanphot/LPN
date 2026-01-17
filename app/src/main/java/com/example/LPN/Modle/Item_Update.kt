
package com.example.LPN.Modle

class Item_Update {

    var br: String ?= null
    var ic: String?=null
    var nm:String? = ""
    var pr:String? = ""
    var quantity: Int=0
    constructor() {}

    constructor(
        br: String,
        ic: String,
        nm:String,
        pr:String,
        quantity: Int

    ) {
        this.br=br
        this.ic = ic
        this.quantity=quantity
        this.nm=nm
        this.pr=pr
    }

}