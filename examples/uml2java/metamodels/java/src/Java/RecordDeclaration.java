/**
 */
package Java;

import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Record Declaration</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Java.RecordDeclaration#getRecordComponents <em>Record Components</em>}</li>
 *   <li>{@link Java.RecordDeclaration#getImplementsInterfaces <em>Implements Interfaces</em>}</li>
 * </ul>
 *
 * @see Java.JavaPackage#getRecordDeclaration()
 * @model
 * @generated
 */
public interface RecordDeclaration extends TypeDeclaration {
	/**
	 * Returns the value of the '<em><b>Record Components</b></em>' containment reference list.
	 * The list contents are of type {@link Java.RecordComponent}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Record Components</em>' containment reference list.
	 * @see Java.JavaPackage#getRecordDeclaration_RecordComponents()
	 * @model containment="true"
	 * @generated
	 */
	EList<RecordComponent> getRecordComponents();

	/**
	 * Returns the value of the '<em><b>Implements Interfaces</b></em>' containment reference list.
	 * The list contents are of type {@link Java.ClassOrInterfaceType}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Implements Interfaces</em>' containment reference list.
	 * @see Java.JavaPackage#getRecordDeclaration_ImplementsInterfaces()
	 * @model containment="true"
	 * @generated
	 */
	EList<ClassOrInterfaceType> getImplementsInterfaces();

} // RecordDeclaration
