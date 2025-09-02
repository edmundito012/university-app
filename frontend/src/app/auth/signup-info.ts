export class SignupInfo {
  username: string;
  password: string;
  firstname: string;
  lastname: string;
  email: string;
  telephone: string;
  role: string[];

  constructor(
    username: string,
    password: string,
    firstname: string,
    lastname: string,
    email: string,
    telephone: string,
    role: string[]
  ) {
    this.username = username;
    this.password = password;
    this.firstname = firstname;
    this.lastname = lastname;
    this.email = email;
    this.telephone = telephone;
    this.role = role;
  }
}
