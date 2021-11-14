package controllers

import models.Patient
import repositories.PatientRepository
import play.api.libs.json._
import play.api.mvc._
import javax.inject.{Inject, Singleton}
import scala.concurrent.ExecutionContext
import scala.concurrent.Future

@Singleton
class PatientController @Inject()(
                                   cc: ControllerComponents,
                                   patientRepository: PatientRepository
                                 )(implicit ec: ExecutionContext) extends AbstractController(cc) {

  def list = Action.async {
    patientRepository.findAll().map { patients =>
      Ok(Json.toJson(patients))
    }
  }

  def create = Action.async(parse.json) { request =>
    request.body.validate[Patient] match {
      case JsSuccess(patient, _) =>
        patientRepository.create(patient).map { createdPatient =>
          Created(Json.toJson(createdPatient))
        }
      case JsError(errors) =>
        Future.successful(BadRequest(Json.obj("errors" -> JsError.toJson(errors))))
    }
  }

  def get(id: Long) = Action.async {
    patientRepository.findById(id).map {
      case Some(patient) => Ok(Json.toJson(patient))
      case None => NotFound(Json.obj("error" -> "Patient not found"))
    }
  }

  def update(id: Long) = Action.async(parse.json) { request =>
    request.body.validate[Patient] match {
      case JsSuccess(patient, _) =>
        patientRepository.update(id, patient).map {
          case Some(updatedPatient) => Ok(Json.toJson(updatedPatient))
          case None => NotFound(Json.obj("error" -> "Patient not found"))
        }
      case JsError(errors) =>
        Future.successful(BadRequest(Json.obj("errors" -> JsError.toJson(errors))))
    }
  }
}
