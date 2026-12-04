import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { vi } from 'vitest';
import { EquipesComponent } from './equipes';
import { Equipe } from '../../models/equipe.model';
import { Entreprise } from '../../models/entreprise.model';

describe('EquipesComponent', () => {
  const equipeApi = 'http://localhost:8080/equipe';
  const entrepriseApi = 'http://localhost:8080/entreprise';
  let fixture: ComponentFixture<EquipesComponent>;
  let component: EquipesComponent;
  let httpMock: HttpTestingController;

  const entreprise: Entreprise = { id: 1, nom: 'Tech Corp', adresse: 'Street' };
  const equipe: Equipe = {
    id: 1,
    nom: 'Alpha Team',
    specialite: 'Backend',
    entreprise: { id: 1, nom: 'Tech Corp' },
  };

  const flushLoads = () => {
    httpMock.expectOne(`${equipeApi}/all`).flush([equipe]);
    httpMock.expectOne(`${entrepriseApi}/all`).flush([entreprise]);
    fixture.detectChanges();
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EquipesComponent],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(EquipesComponent);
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

  it('should create and load equipes and entreprises', () => {
    expect(component).toBeTruthy();
    expect(component.equipes()).toEqual([equipe]);
    expect(component.entreprises()).toEqual([entreprise]);
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Alpha Team');
  });

  it('should display an empty state when there is no equipe', () => {
    component.load();
    httpMock.expectOne(`${equipeApi}/all`).flush([]);
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain(
      'Aucune ',
    );
  });

  it('should open the create form and reset the selection', () => {
    component.openAdd();
    fixture.detectChanges();

    expect(component.showForm()).toBe(true);
    expect(component.editMode()).toBe(false);
    expect(component.selectedEntrepriseId()).toBeNull();
    expect(component.current()).toEqual({ nom: '', specialite: '' });
  });

  it('should update the current equipe fields', () => {
    component.update('nom', 'Beta Team');
    component.update('specialite', 'Frontend');

    expect(component.current().nom).toBe('Beta Team');
    expect(component.current().specialite).toBe('Frontend');
  });

  it('should edit an existing equipe and preselect its entreprise', () => {
    component.edit(equipe);
    fixture.detectChanges();

    expect(component.editMode()).toBe(true);
    expect(component.selectedEntrepriseId()).toBe(1);
    expect(component.current()).toEqual(equipe);
  });

  it('should cancel the form', () => {
    component.openAdd();
    component.cancel();

    expect(component.showForm()).toBe(false);
  });

  it('should create an equipe with its entreprise and reload the list', () => {
    component.openAdd();
    component.update('nom', 'Gamma Team');
    component.update('specialite', 'DevOps');
    component.selectedEntrepriseId.set(1);
    component.save();

    const createReq = httpMock.expectOne(`${equipeApi}/add`);
    expect(createReq.request.method).toBe('POST');
    expect(createReq.request.body.entreprise).toEqual({ id: 1 });
    createReq.flush({ id: 2, nom: 'Gamma Team', specialite: 'DevOps' });

    httpMock.expectOne(`${equipeApi}/all`).flush([equipe]);
    expect(component.showForm()).toBe(false);
  });

  it('should create an equipe without an entreprise', () => {
    component.openAdd();
    component.update('nom', 'Solo Team');
    component.save();

    const createReq = httpMock.expectOne(`${equipeApi}/add`);
    expect(createReq.request.body.entreprise).toBeUndefined();
    createReq.flush({ id: 3, nom: 'Solo Team', specialite: '' });

    httpMock.expectOne(`${equipeApi}/all`).flush([equipe]);
  });

  it('should update an equipe and reload the list', () => {
    component.edit(equipe);
    component.update('nom', 'Updated Team');
    component.save();

    const updateReq = httpMock.expectOne(`${equipeApi}/update`);
    expect(updateReq.request.method).toBe('PUT');
    expect(updateReq.request.body.nom).toBe('Updated Team');
    updateReq.flush({ ...equipe, nom: 'Updated Team' });

    httpMock.expectOne(`${equipeApi}/all`).flush([equipe]);
  });

  it('should delete an equipe after confirmation and reload the list', () => {
    component.delete(1);

    expect(window.confirm).toHaveBeenCalled();
    const deleteReq = httpMock.expectOne(`${equipeApi}/delete/1`);
    expect(deleteReq.request.method).toBe('DELETE');
    deleteReq.flush(null);

    httpMock.expectOne(`${equipeApi}/all`).flush([]);
  });

  it('should not delete an equipe when the confirmation is cancelled', () => {
    vi.mocked(window.confirm).mockReturnValue(false);

    component.delete(1);

    expect(window.confirm).toHaveBeenCalled();
    httpMock.expectNone(`${equipeApi}/delete/1`);
  });
});
