import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { ProjetService } from './projet.service';
import { Projet } from '../models/projet.model';

describe('ProjetService', () => {
  const api = 'http://localhost:8080/projet';
  let service: ProjetService;
  let httpMock: HttpTestingController;

  const projet: Projet = { id: 1, sujet: 'Cloud Migration' };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ProjetService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('should get all projets', () => {
    service.getAll().subscribe((result) => expect(result).toEqual([projet]));

    const req = httpMock.expectOne(`${api}/all`);
    expect(req.request.method).toBe('GET');
    req.flush([projet]);
  });

  it('should get a projet by id', () => {
    service.getById(1).subscribe((result) => expect(result).toEqual(projet));

    const req = httpMock.expectOne(`${api}/get/1`);
    expect(req.request.method).toBe('GET');
    req.flush(projet);
  });

  it('should add a projet', () => {
    service.add(projet).subscribe((result) => expect(result).toEqual(projet));

    const req = httpMock.expectOne(`${api}/add`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(projet);
    req.flush(projet);
  });

  it('should update a projet', () => {
    service.update(projet).subscribe((result) => expect(result).toEqual(projet));

    const req = httpMock.expectOne(`${api}/update`);
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual(projet);
    req.flush(projet);
  });

  it('should delete a projet', () => {
    service.delete(1).subscribe();

    const req = httpMock.expectOne(`${api}/delete/1`);
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });
});
