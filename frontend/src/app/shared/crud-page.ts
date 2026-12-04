import { Directive, OnInit, signal } from '@angular/core';
import { Observable } from 'rxjs';

/** Minimal CRUD contract shared by the entity services. */
export interface CrudService<T> {
  getAll(): Observable<T[]>;
  add(item: T): Observable<T>;
  update(item: T): Observable<T>;
  delete(id: number): Observable<void>;
}

/**
 * Shared state and behaviour for the CRUD pages (list, create, update, delete).
 * Subclasses only provide the service, an empty item and their delete message,
 * and may override the optional hooks when they need extra data or state.
 */
@Directive()
export abstract class CrudPage<T extends { id?: number }> implements OnInit {
  protected abstract readonly service: CrudService<T>;
  protected abstract readonly deleteMessage: string;

  readonly items = signal<T[]>([]);
  readonly showForm = signal(false);
  readonly editMode = signal(false);
  readonly current = signal<T>(this.emptyItem());

  /** Optional hooks for pages that need extra data or state. */
  protected onInit?(): void;
  protected onOpenAdd?(): void;
  protected onEdit?(item: T): void;
  protected buildPayload?(item: T): T;

  protected abstract emptyItem(): T;

  ngOnInit(): void {
    this.load();
    this.onInit?.();
  }

  load(): void {
    this.service.getAll().subscribe(data => this.items.set(data));
  }

  openAdd(): void {
    this.current.set(this.emptyItem());
    this.onOpenAdd?.();
    this.editMode.set(false);
    this.showForm.set(true);
  }

  edit(item: T): void {
    this.current.set({ ...item });
    this.onEdit?.(item);
    this.editMode.set(true);
    this.showForm.set(true);
  }

  save(): void {
    const payload = { ...this.current() };
    const item = this.buildPayload ? this.buildPayload(payload) : payload;
    const request = this.editMode()
      ? this.service.update(item)
      : this.service.add(item);
    request.subscribe(() => {
      this.load();
      this.cancel();
    });
  }

  delete(id: number): void {
    if (confirm(this.deleteMessage)) {
      this.service.delete(id).subscribe(() => this.load());
    }
  }

  cancel(): void {
    this.showForm.set(false);
  }

  update(field: keyof T, value: T[keyof T]): void {
    this.current.update(current => ({ ...current, [field]: value }));
  }
}
