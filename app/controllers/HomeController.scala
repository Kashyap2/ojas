package controllers

import play.api.mvc._

class HomeController(cc: ControllerComponents) extends AbstractController(cc) {
  def index = Action {
    Ok("Welcome to Doctor-Patient Matchmaking Service")
  }
}