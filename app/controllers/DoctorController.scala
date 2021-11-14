package controllers

import models.Doctor
import repositories.DoctorRepository
import play.api.libs.json._
import play.api.mvc._
import javax.inject.{Inject, Singleton}
import scala.concurrent.ExecutionContext
import scala.concurrent.Future

@Singleton
class DoctorController @Inject()(
                                  cc: ControllerComponents,
                                  doctorRepository: DoctorRepository
                                )(implicit ec: ExecutionContext) extends AbstractController(cc) {

  def list = Action.async {
    doctorRepository.findAll().map { doctors =>
      Ok(Json.toJson(doctors))
    }
  }

  def create = Action.async(parse.json) { request =>
    request.body.validate[Doctor] match {
      case JsSuccess(doctor, _) =>
        doctorRepository.create(doctor).map { createdDoctor =>
          Created(Json.toJson(createdDoctor))
        }
      case JsError(errors) =>
        Future.successful(BadRequest(Json.obj("errors" -> JsError.toJson(errors))))
    }
  }

  def get(id: Long) = Action.async {
    doctorRepository.findById(id).map {
      case Some(doctor) => Ok(Json.toJson(doctor))
      case None => NotFound(Json.obj("error" -> "Doctor not found"))
    }
  }

  def update(id: Long) = Action.async(parse.json) { request =>
    request.body.validate[Doctor] match {
      case JsSuccess(doctor, _) =>
        doctorRepository.update(id, doctor).map {
          case Some(updatedDoctor) => Ok(Json.toJson(updatedDoctor))
          case None => NotFound(Json.obj("error" -> "Doctor not found"))
        }
      case JsError(errors) =>
        Future.successful(BadRequest(Json.obj("errors" -> JsError.toJson(errors))))
    }
  }
}
