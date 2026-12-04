import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { EntrepriseService } from './entreprise.service';
import { Entreprise } from '../models/entreprise.model';

describe('EntrepriseService', () => {
  const api = 'http://localhost:8080/entreprise';
  let service: EntrepriseService;
  let httpMock: HttpTestingController;

  const entreprise: Entreprise = {
    id: 1,
    nom: 'Tech Corp',
    adresse: '123 Innovation Street',
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(EntrepriseService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('should get all entreprises', () => {
    service.getAll().subscribe((result) => expect(result).toEqual([entreprise]));

    const req = httpMock.expectOne(`${api}/all`);
    expect(req.request.method).toBe('GET');
    req.flush([entreprise]);
  });

  it('should get an entreprise by id', () => {
    service.getById(1).subscribe((result) => expect(result).toEqual(entreprise));

    const req = httpMock.expectOne(`${api}/get/1`);
    expect(req.request.method).toBe('GET');
    req.flush(entreprise);
  });

  it('should add an entreprise', () => {
    service.add(entreprise).subscribe((result) => expect(result).toEqual(entreprise));

    const req = httpMock.expectOne(`${api}/add`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(entreprise);
    req.flush(entreprise);
  });

  it('should update an entreprise', () => {
    service.update(entreprise).subscribe((result) => expect(result).toEqual(entreprise));

    const req = httpMock.expectOne(`${api}/update`);
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual(entreprise);
    req.flush(entreprise);
  });

  it('should delete an entreprise', () => {
    service.delete(1).subscribe();

    const req = httpMock.expectOne(`${api}/delete/1`);
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });
});
