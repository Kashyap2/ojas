package repositories

import models.Patient
import javax.inject.{Inject, Singleton}
import scala.concurrent.Future
import scala.collection.mutable

@Singleton
class PatientRepository @Inject()() {
  // In-memory storage for demo purposes
  private val patients = mutable.Map[Long, Patient]()
  private var nextId = 1L

  def create(patient: Patient): Future[Patient] = {
    val id = nextId
    nextId += 1
    val newPatient = patient.copy(id = Some(id))
    patients(id) = newPatient
    Future.successful(newPatient)
  }

  def findById(id: Long): Future[Option[Patient]] = {
    Future.successful(patients.get(id))
  }

  def findAll(): Future[List[Patient]] = {
    Future.successful(patients.values.toList)
  }

  def update(id: Long, patient: Patient): Future[Option[Patient]] = {
    patients.get(id) match {
      case Some(_) =>
        val updatedPatient = patient.copy(id = Some(id))
        patients(id) = updatedPatient
        Future.successful(Some(updatedPatient))
      case None => Future.successful(None)
    }
  }
}