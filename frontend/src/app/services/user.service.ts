import {inject, Injectable} from '@angular/core';
import {Observable} from 'rxjs';
import {HttpClient} from '@angular/common/http';

@Injectable({
  providedIn: 'root'
})
export class UserService {

  private studentUrl = 'http://localhost:8080/exampleSecurity/';
  private teacherUrl = 'http://localhost:8080/exampleSecurity/teacher';

  private http = inject(HttpClient);

  getStudentPage(): Observable<string> {
    return this.http.get(this.studentUrl, { responseType: 'text' });
  }

  getTeacherPage(): Observable<string> {
    return this.http.get(this.teacherUrl, { responseType: 'text' });
  }
}

