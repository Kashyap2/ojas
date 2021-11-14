package repositories

import models.Doctor
import javax.inject.{Inject, Singleton}
import scala.concurrent.Future
import scala.collection.mutable

@Singleton
class DoctorRepository @Inject()() {
  // In-memory storage for demo purposes
  private val doctors = mutable.Map[Long, Doctor]()
  private var nextId = 1L

  def create(doctor: Doctor): Future[Doctor] = {
    val id = nextId
    nextId += 1
    val newDoctor = doctor.copy(id = Some(id))
    doctors(id) = newDoctor
    Future.successful(newDoctor)
  }

  def findById(id: Long): Future[Option[Doctor]] = {
    Future.successful(doctors.get(id))
  }

  def findAll(): Future[List[Doctor]] = {
    Future.successful(doctors.values.toList)
  }

  def update(id: Long, doctor: Doctor): Future[Option[Doctor]] = {
    doctors.get(id) match {
      case Some(_) =>
        val updatedDoctor = doctor.copy(id = Some(id))
        doctors(id) = updatedDoctor
        Future.successful(Some(updatedDoctor))
      case None => Future.successful(None)
    }
  }

  def findBySpecialization(specialization: String): Future[List[Doctor]] = {
    Future.successful(
      doctors.values.filter(_.specialization.toLowerCase.contains(specialization.toLowerCase)).toList
    )
  }

  def findAvailableByLocation(location: String): Future[List[Doctor]] = {
    Future.successful(
      doctors.values.filter(d => d.isAvailable && d.location.toLowerCase.contains(location.toLowerCase)).toList
    )
  }
}
