package com.example.ui.navigation

object Routes {
  const val ROUTE_DASHBOARD = "dashboard"
  const val ROUTE_FLOCK = "flock"
  const val ROUTE_BREEDING = "breeding"
  const val ROUTE_COOPS_HEALTH = "coops_health"
  const val ROUTE_LEDGER = "ledger"
  const val ROUTE_BIRD_DETAIL = "bird_detail/{birdId}"

  fun birdDetail(birdId: Long): String = "bird_detail/$birdId"
}
