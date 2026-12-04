import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { ProjetDetailleService } from './projet-detaille.service';
import { ProjetDetaille } from '../models/projet-detaille.model';

describe('ProjetDetailleService', () => {
  const api = 'http://localhost:8080/projet-detaille';
  let service: ProjetDetailleService;
  let httpMock: HttpTestingController;

  const projetDetaille: ProjetDetaille = {
    id: 1,
    description: 'Backend microservices setup',
    technologie: 'Spring Boot',
    coutProvisoire: 15000,
    dateDebut: '2025-01-15',
    projet: { id: 1 },
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ProjetDetailleService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('should get all projets detailles', () => {
    service.getAll().subscribe((result) => expect(result).toEqual([projetDetaille]));

    const req = httpMock.expectOne(`${api}/all`);
    expect(req.request.method).toBe('GET');
    req.flush([projetDetaille]);
  });

  it('should get a projet detaille by id', () => {
    service.getById(1).subscribe((result) => expect(result).toEqual(projetDetaille));

    const req = httpMock.expectOne(`${api}/get/1`);
    expect(req.request.method).toBe('GET');
    req.flush(projetDetaille);
  });

  it('should add a projet detaille', () => {
    service
      .add(projetDetaille)
      .subscribe((result) => expect(result).toEqual(projetDetaille));

    const req = httpMock.expectOne(`${api}/add`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(projetDetaille);
    req.flush(projetDetaille);
  });

  it('should update a projet detaille', () => {
    service
      .update(projetDetaille)
      .subscribe((result) => expect(result).toEqual(projetDetaille));

    const req = httpMock.expectOne(`${api}/update`);
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual(projetDetaille);
    req.flush(projetDetaille);
  });

  it('should delete a projet detaille', () => {
    service.delete(1).subscribe();

    const req = httpMock.expectOne(`${api}/delete/1`);
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });

  it('should assign a projet detaille to a projet', () => {
    service
      .assignToProjet(1, 2)
      .subscribe((result) => expect(result).toEqual(projetDetaille));

    const req = httpMock.expectOne(`${api}/assign-projet/1/2`);
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual({});
    req.flush(projetDetaille);
  });
});
