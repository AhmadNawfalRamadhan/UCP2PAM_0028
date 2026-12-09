package com.example.ternakku.uicontroller.route

object DestinasiDetail : DestinasiNavigasi {
    override val route = "detail"
    override val judul = "Detail Hewan"
    const val itemIdArg = "itemId"
    val routeWithArgs = "$route/{$itemIdArg}"
}