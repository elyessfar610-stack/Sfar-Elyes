import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { vi } from 'vitest';
import { ProjetsDetaillesComponent } from './projets-detailles';
import { ProjetDetaille } from '../../models/projet-detaille.model';
import { Projet } from '../../models/projet.model';

describe('ProjetsDetaillesComponent', () => {
  const projetDetailleApi = 'http://localhost:8080/projet-detaille';
  const projetApi = 'http://localhost:8080/projet';
  let fixture: ComponentFixture<ProjetsDetaillesComponent>;
  let component: ProjetsDetaillesComponent;
  let httpMock: HttpTestingController;

  const projet: Projet = { id: 1, sujet: 'Cloud Migration' };
  const projetDetaille: ProjetDetaille = {
    id: 1,
    description: 'Backend microservices setup',
    technologie: 'Spring Boot',
    coutProvisoire: 15000,
    dateDebut: '2025-01-15',
    projet: { id: 1 },
  };

  const flushLoads = () => {
    httpMock.expectOne(`${projetDetailleApi}/all`).flush([projetDetaille]);
    httpMock.expectOne(`${projetApi}/all`).flush([projet]);
    fixture.detectChanges();
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ProjetsDetaillesComponent],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(ProjetsDetaillesComponent);
    component = fixture.componentInstance;
    httpMock = TestBed.inject(HttpTestingController);
    vi.spyOn(window, 'confirm').mockReturnValue(true);
    fixture.detectChanges();
    flushLoads();
  });

  afterEach(() => {
    httpMock.verify();
    vi.restoreAllMocks();
  });

  it('should create and load the projets detailles and projets', () => {
    expect(component).toBeTruthy();
    expect(component.projetsDetailles()).toEqual([projetDetaille]);
    expect(component.projets()).toEqual([projet]);
    const text = (fixture.nativeElement as HTMLElement).textContent;
    expect(text).toContain('Backend microservices setup');
    expect(text).toContain('Spring Boot');
  });

  it('should display an empty state when there is no projet detaille', () => {
    component.load();
    httpMock.expectOne(`${projetDetailleApi}/all`).flush([]);
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain(
      'Aucun projet',
    );
  });

  it('should open the create form and reset the selection', () => {
    component.openAdd();
    fixture.detectChanges();

    expect(component.showForm()).toBe(true);
    expect(component.editMode()).toBe(false);
    expect(component.selectedProjetId()).toBeNull();
    expect(component.current()).toEqual({
      description: '',
      technologie: '',
      coutProvisoire: 0,
      dateDebut: '',
    });
  });

  it('should update the current projet detaille fields', () => {
    component.update('description', 'New description');
    component.update('coutProvisoire', 4200);

    expect(component.current().description).toBe('New description');
    expect(component.current().coutProvisoire).toBe(4200);
  });

  it('should edit an existing projet detaille and preselect its projet', () => {
    component.edit(projetDetaille);
    fixture.detectChanges();

    expect(component.editMode()).toBe(true);
    expect(component.selectedProjetId()).toBe(1);
    expect(component.current()).toEqual(projetDetaille);
  });

  it('should cancel the form', () => {
    component.openAdd();
    component.cancel();

    expect(component.showForm()).toBe(false);
  });

  it('should create a projet detaille with its projet and reload the list', () => {
    component.openAdd();
    component.update('description', 'Mobile application');
    component.update('technologie', 'Flutter');
    component.update('coutProvisoire', 12000);
    component.update('dateDebut', '2025-02-01');
    component.selectedProjetId.set(1);
    component.save();

    const createReq = httpMock.expectOne(`${projetDetailleApi}/add`);
    expect(createReq.request.method).toBe('POST');
    expect(createReq.request.body.projet).toEqual({ id: 1 });
    createReq.flush({ id: 2, description: 'Mobile application', technologie: 'Flutter' });

    httpMock.expectOne(`${projetDetailleApi}/all`).flush([projetDetaille]);
    expect(component.showForm()).toBe(false);
  });

  it('should create a projet detaille without a projet', () => {
    component.openAdd();
    component.update('description', 'Standalone');
    component.save();

    const createReq = httpMock.expectOne(`${projetDetailleApi}/add`);
    expect(createReq.request.body.projet).toBeUndefined();
    createReq.flush({ id: 3, description: 'Standalone', technologie: '' });

    httpMock.expectOne(`${projetDetailleApi}/all`).flush([projetDetaille]);
  });

  it('should update a projet detaille and reload the list', () => {
    component.edit(projetDetaille);
    component.update('description', 'Updated description');
    component.save();

    const updateReq = httpMock.expectOne(`${projetDetailleApi}/update`);
    expect(updateReq.request.method).toBe('PUT');
    expect(updateReq.request.body.description).toBe('Updated description');
    updateReq.flush({ ...projetDetaille, description: 'Updated description' });

    httpMock.expectOne(`${projetDetailleApi}/all`).flush([projetDetaille]);
  });

  it('should delete a projet detaille after confirmation and reload the list', () => {
    component.delete(1);

    expect(window.confirm).toHaveBeenCalled();
    const deleteReq = httpMock.expectOne(`${projetDetailleApi}/delete/1`);
    expect(deleteReq.request.method).toBe('DELETE');
    deleteReq.flush(null);

    httpMock.expectOne(`${projetDetailleApi}/all`).flush([]);
  });

  it('should not delete a projet detaille when the confirmation is cancelled', () => {
    vi.mocked(window.confirm).mockReturnValue(false);

    component.delete(1);

    expect(window.confirm).toHaveBeenCalled();
    httpMock.expectNone(`${projetDetailleApi}/delete/1`);
  });
});
