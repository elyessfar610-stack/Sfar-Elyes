import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { vi } from 'vitest';
import { ProjetsComponent } from './projets';
import { Projet } from '../../models/projet.model';

describe('ProjetsComponent', () => {
  const api = 'http://localhost:8080/projet';
  let fixture: ComponentFixture<ProjetsComponent>;
  let component: ProjetsComponent;
  let httpMock: HttpTestingController;

  const projet: Projet = { id: 1, sujet: 'Cloud Migration' };

  const flushInitialLoad = (data: Projet[] = []) => {
    httpMock.expectOne(`${api}/all`).flush(data);
    fixture.detectChanges();
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ProjetsComponent],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(ProjetsComponent);
    component = fixture.componentInstance;
    httpMock = TestBed.inject(HttpTestingController);
    vi.spyOn(window, 'confirm').mockReturnValue(true);
    fixture.detectChanges();
    flushInitialLoad([projet]);
  });

  afterEach(() => {
    httpMock.verify();
    vi.restoreAllMocks();
  });

  it('should create and load the projets', () => {
    expect(component).toBeTruthy();
    expect(component.projets()).toEqual([projet]);
    expect((fixture.nativeElement as HTMLElement).textContent).toContain(
      'Cloud Migration',
    );
  });

  it('should display an empty state when there is no projet', () => {
    component.load();
    httpMock.expectOne(`${api}/all`).flush([]);
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain(
      'Aucun projet enregistr',
    );
  });

  it('should open the create form', () => {
    component.openAdd();
    fixture.detectChanges();

    expect(component.showForm()).toBe(true);
    expect(component.editMode()).toBe(false);
    expect(component.current()).toEqual({ sujet: '' });
  });

  it('should update the current projet subject', () => {
    component.update('sujet', 'New subject');

    expect(component.current().sujet).toBe('New subject');
  });

  it('should edit an existing projet', () => {
    component.edit(projet);
    fixture.detectChanges();

    expect(component.editMode()).toBe(true);
    expect(component.current()).toEqual(projet);
  });

  it('should cancel the form', () => {
    component.openAdd();
    component.cancel();

    expect(component.showForm()).toBe(false);
  });

  it('should create a projet and reload the list', () => {
    component.openAdd();
    component.update('sujet', 'New Project');
    component.save();

    const createReq = httpMock.expectOne(`${api}/add`);
    expect(createReq.request.method).toBe('POST');
    expect(createReq.request.body).toEqual({ sujet: 'New Project' });
    createReq.flush({ id: 2, sujet: 'New Project' });

    httpMock.expectOne(`${api}/all`).flush([projet]);
    expect(component.showForm()).toBe(false);
  });

  it('should update a projet and reload the list', () => {
    component.edit(projet);
    component.update('sujet', 'Updated Project');
    component.save();

    const updateReq = httpMock.expectOne(`${api}/update`);
    expect(updateReq.request.method).toBe('PUT');
    expect(updateReq.request.body.sujet).toBe('Updated Project');
    updateReq.flush({ ...projet, sujet: 'Updated Project' });

    httpMock.expectOne(`${api}/all`).flush([projet]);
  });

  it('should delete a projet after confirmation and reload the list', () => {
    component.delete(1);

    expect(window.confirm).toHaveBeenCalled();
    const deleteReq = httpMock.expectOne(`${api}/delete/1`);
    expect(deleteReq.request.method).toBe('DELETE');
    deleteReq.flush(null);

    httpMock.expectOne(`${api}/all`).flush([]);
  });

  it('should not delete a projet when the confirmation is cancelled', () => {
    vi.mocked(window.confirm).mockReturnValue(false);

    component.delete(1);

    expect(window.confirm).toHaveBeenCalled();
    httpMock.expectNone(`${api}/delete/1`);
  });
});
