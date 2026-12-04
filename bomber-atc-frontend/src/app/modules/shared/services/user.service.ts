import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { User } from '../models/user';
import { switchIfEmpty } from '../rx/switch-if-empty';
import { LocalStorageService } from './local-storage.service';

@Injectable({
  providedIn: 'root'
})
export class UserService {

  constructor(private readonly storage: LocalStorageService) {
  }

  getUser(): Observable<User | null> {
    return this.storage.load<User>('bomber.atc.user')
        .pipe(switchIfEmpty(of(null)));
  }

  saveUser(user: User) {
    this.storage.save('bomber.atc.user', user);
  }

  removeUser() {
    this.storage.remove('bomber.atc.user');
  }
}
